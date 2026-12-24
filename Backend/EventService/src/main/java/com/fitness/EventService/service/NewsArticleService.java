package com.fitness.EventService.service;

import com.fitness.EventService.dto.response.NewsArticleResponseDto;

import java.util.List;

public interface NewsArticleService {

    List<NewsArticleResponseDto> getAllArticle();
}