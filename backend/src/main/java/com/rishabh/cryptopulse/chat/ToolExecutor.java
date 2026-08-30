package com.rishabh.cryptopulse.chat;

import com.fasterxml.jackson.databind.JsonNode;
import com.rishabh.cryptopulse.dto.CryptoPriceResponse;
import com.rishabh.cryptopulse.dto.CryptoTrendResponse;
import com.rishabh.cryptopulse.dto.NewsArticleResponse;
import com.rishabh.cryptopulse.service.CryptoService;
import com.rishabh.cryptopulse.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ToolExecutor {

    private final CryptoService cryptoService;
    private final NewsService newsService;

    /**
     * Dispatches a tool_use block from the model to the matching backend
     * service and returns a plain-text result to feed back as a tool_result.
     * Summarize/translate are intentionally NOT implemented here — those are
     * better done by letting the model itself produce the summary/translation
     * as its final answer once it has the raw text, rather than us calling
     * a second model internally. Only tools that need REAL, live data
     * (price, trend, news) hit external services.
     */
    public String execute(String toolName, JsonNode input) {
        return switch (toolName) {
            case "get_crypto_price" -> formatPrice(cryptoService.getPrice(input.path("coin_id").asText()));
            case "get_crypto_trend" -> formatTrend(cryptoService.getTrend(
                    input.path("coin_id").asText(), input.path("days").asInt(7)));
            case "get_latest_news" -> formatNews(newsService.getLatestNews(input.path("query").asText()));
            default -> "Unknown tool: " + toolName;
        };
    }

    private String formatPrice(CryptoPriceResponse p) {
        return "%s (%s): $%s USD, 24h change: %s%%, market cap: $%s".formatted(
                p.coinId(), p.symbol().toUpperCase(), p.priceUsd(), p.change24hPercent(), p.marketCapUsd());
    }

    private String formatTrend(CryptoTrendResponse t) {
        if (t.points().isEmpty()) return "No trend data found for " + t.coinId();
        var first = t.points().get(0);
        var last = t.points().get(t.points().size() - 1);
        return "%s over %d days: started at $%s, now at $%s (%d data points)".formatted(
                t.coinId(), t.days(), first.priceUsd(), last.priceUsd(), t.points().size());
    }

    private String formatNews(List<NewsArticleResponse> articles) {
        if (articles.isEmpty()) return "No news articles found.";
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(5, articles.size());
        for (int i = 0; i < limit; i++) {
            var a = articles.get(i);
            sb.append("- [%s] %s — %s (%s)\n".formatted(a.source(), a.title(), a.url(), a.publishedAt()));
            if (a.content() != null) {
                sb.append("  content: ").append(a.content()).append("\n");
            }
        }
        return sb.toString();
    }
}
