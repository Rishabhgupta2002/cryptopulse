package com.rishabh.cryptopulse.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.rishabh.cryptopulse.dto.NewsArticleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NewsService {

    private final WebClient newsApiClient;

    @Cacheable(value = "cryptoNews", key = "#query")
    public List<NewsArticleResponse> getLatestNews(String query) {
        JsonNode response = newsApiClient.get()
                .uri(uriBuilder -> uriBuilder.path("/everything")
                        .queryParam("q", query)
                        .queryParam("sortBy", "publishedAt")
                        .queryParam("language", "en")
                        .queryParam("pageSize", 15)
                        .build())
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        List<NewsArticleResponse> articles = new ArrayList<>();
        if (response != null && response.has("articles")) {
            for (JsonNode a : response.get("articles")) {
                articles.add(new NewsArticleResponse(
                        a.path("title").asText(),
                        a.path("description").asText(null),
                        a.path("content").asText(null),
                        a.path("url").asText(),
                        a.path("source").path("name").asText(),
                        a.path("publishedAt").asText()
                ));
            }
        }
        return articles;
    }
}
