package com.rishabh.cryptopulse.dto;

public record NewsArticleResponse(
        String title,
        String description,
        String content,
        String url,
        String source,
        String publishedAt
) {}
