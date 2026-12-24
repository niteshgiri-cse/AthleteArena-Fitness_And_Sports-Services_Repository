package com.fitness.EventService.controller;

import com.fitness.EventService.dto.response.NewsArticleResponseDto;
import com.fitness.EventService.service.NewsArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/news")
@RequiredArgsConstructor
public class NewsArticleController {

    private final NewsArticleService newsArticleService;

    @GetMapping("/articles")
    public ResponseEntity<List<NewsArticleResponseDto>> getAllArticle() {

        List<NewsArticleResponseDto> articles =
                newsArticleService.getAllArticle();

        return ResponseEntity.ok(articles);
    }
}