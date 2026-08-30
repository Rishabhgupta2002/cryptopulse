package com.rishabh.cryptopulse.dto;

import java.math.BigDecimal;
import java.util.List;

public record CryptoTrendResponse(
        String coinId,
        int days,
        List<TrendPoint> points
) {
    public record TrendPoint(long timestampMs, BigDecimal priceUsd) {}
}
