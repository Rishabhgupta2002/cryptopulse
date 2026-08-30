package com.rishabh.cryptopulse.controller;

import com.rishabh.cryptopulse.dto.NewsArticleResponse;
import com.rishabh.cryptopulse.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;

    @GetMapping
    public List<NewsArticleResponse> getNews(@RequestParam(defaultValue = "cryptocurrency") String query) {
        return newsService.getLatestNews(query);
    }
}
