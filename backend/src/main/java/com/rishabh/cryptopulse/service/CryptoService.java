package com.rishabh.cryptopulse.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.rishabh.cryptopulse.dto.CryptoPriceResponse;
import com.rishabh.cryptopulse.dto.CryptoTrendResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CryptoService {

    private final WebClient coinGeckoClient;

    /**
     * Cached for a short window since CoinGecko's free tier is rate-limited
     * and prices don't need sub-minute freshness for this use case.
     */
    @Cacheable(value = "cryptoPrices", key = "#coinId")
    public CryptoPriceResponse getPrice(String coinId) {
        JsonNode response = coinGeckoClient.get()
                .uri(uriBuilder -> uriBuilder.path("/coins/markets")
                        .queryParam("vs_currency", "usd")
                        .queryParam("ids", coinId)
                        .build())
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null || !response.isArray() || response.isEmpty()) {
            throw new IllegalArgumentException("No data found for coin: " + coinId);
        }

        JsonNode coin = response.get(0);
        return new CryptoPriceResponse(
                coin.path("id").asText(),
                coin.path("symbol").asText(),
                BigDecimal.valueOf(coin.path("current_price").asDouble()),
                BigDecimal.valueOf(coin.path("price_change_percentage_24h").asDouble(0)),
                BigDecimal.valueOf(coin.path("market_cap").asDouble())
        );
    }

    @Cacheable(value = "cryptoTrends", key = "#coinId + '-' + #days")
    public CryptoTrendResponse getTrend(String coinId, int days) {
        JsonNode response = coinGeckoClient.get()
                .uri(uriBuilder -> uriBuilder.path("/coins/{id}/market_chart")
                        .queryParam("vs_currency", "usd")
                        .queryParam("days", days)
                        .build(coinId))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        List<CryptoTrendResponse.TrendPoint> points = new ArrayList<>();
        if (response != null && response.has("prices")) {
            for (JsonNode pricePoint : response.get("prices")) {
                long timestamp = pricePoint.get(0).asLong();
                BigDecimal price = BigDecimal.valueOf(pricePoint.get(1).asDouble());
                points.add(new CryptoTrendResponse.TrendPoint(timestamp, price));
            }
        }

        return new CryptoTrendResponse(coinId, days, points);
    }
}
