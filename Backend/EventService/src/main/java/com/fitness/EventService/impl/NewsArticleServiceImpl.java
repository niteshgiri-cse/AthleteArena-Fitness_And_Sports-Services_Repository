package com.fitness.EventService.impl;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fitness.EventService.dto.response.NewsArticleResponseDto;
import com.fitness.EventService.service.NewsArticleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriBuilder;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Function;

@Slf4j
@Service
@RequiredArgsConstructor
public class NewsArticleServiceImpl implements NewsArticleService {

    private static final String NEWS_CACHE_KEY = "sports_news";
    private static final String NEWS_BACKUP_CACHE_KEY = "sports_news_backup";

    private static final long CACHE_TTL = 43200L;
    private static final long BACKUP_CACHE_TTL = 604800L;

    private final WebClient newsWebClient;
    private final RedisService redisService;

    @Value("${news.api-key}")
    private String apiKey;

    @Override
    public List<NewsArticleResponseDto> getAllArticle() {

        // Check Redis cache first
        List<NewsArticleResponseDto> cached =
                redisService.get(
                        NEWS_CACHE_KEY,
                        new TypeReference<List<NewsArticleResponseDto>>() {}
                );

        if (cached != null) {
            return cached;
        }

        try {

            List<NewsArticleResponseDto> articles = fetchNews();

            redisService.set(NEWS_CACHE_KEY, articles, CACHE_TTL);
            redisService.set(
                    NEWS_BACKUP_CACHE_KEY,
                    articles,
                    BACKUP_CACHE_TTL
            );

            return articles;

        } catch (Exception e) {

            log.error("NewsAPI request failed", e);

            List<NewsArticleResponseDto> backup =
                    redisService.get(
                            NEWS_BACKUP_CACHE_KEY,
                            new TypeReference<List<NewsArticleResponseDto>>() {}
                    );

            if (backup != null) {
                return backup;
            }

            throw new IllegalStateException(
                    "News service is temporarily unavailable",
                    e
            );
        }
    }

    private List<NewsArticleResponseDto> fetchNews() {

        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(15);

        JsonNode response = newsWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v2/everything")
                        .queryParam(
                                "q",
                                "(sports OR olympics OR fitness OR competition)"
                        )
                        .queryParam("from", from)
                        .queryParam("to", today)
                        .queryParam("sortBy", "publishedAt")
                        .queryParam("language", "en")
                        .queryParam("pageSize", 20)
                        .build())
                .header("X-Api-Key", apiKey)
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        clientResponse -> clientResponse.bodyToMono(String.class)
                                .defaultIfEmpty("")
                                .map(body -> new IllegalStateException(
                                        "NewsAPI error: HTTP "
                                                + clientResponse.statusCode()
                                                + " - " + body
                                ))
                )
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null ||
                !"ok".equals(response.path("status").asText())) {
            throw new IllegalStateException("Invalid NewsAPI response");
        }

        JsonNode articlesNode = response.path("articles");

        if (!articlesNode.isArray()) {
            return Collections.emptyList();
        }

        List<NewsArticleResponseDto> result = new ArrayList<>();

        for (JsonNode article : articlesNode) {

            String title = article.path("title").asText("");
            String image = article.path("urlToImage").asText("");
            String url = article.path("url").asText("");

            if (title.isBlank() || image.isBlank() || url.isBlank()) {
                continue;
            }

            String source = article.path("source")
                    .path("name").asText(null);

            String author = article.path("author").asText(null);

            String publishedAt = formatDate(
                    article.path("publishedAt").asText(null)
            );

            String id = UUID.nameUUIDFromBytes(
                    url.getBytes(StandardCharsets.UTF_8)
            ).toString();

            result.add(
                    NewsArticleResponseDto.builder()
                            .id(id)
                            .title(title)
                            .image(image)
                            .url(url)
                            .category("Sports")
                            .source(source)
                            .author(author)
                            .publishedAt(publishedAt)
                            .build()
            );
        }

        return result;
    }

    private String formatDate(String dateStr) {

        if (dateStr == null || dateStr.isBlank()) {
            return "";
        }

        try {
            return OffsetDateTime.parse(dateStr)
                    .toLocalDate()
                    .toString();

        } catch (Exception e) {
            log.warn("Invalid publication date: {}", dateStr);
            return "";
        }
    }
}
