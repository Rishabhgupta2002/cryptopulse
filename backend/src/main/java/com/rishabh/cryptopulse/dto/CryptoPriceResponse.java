package com.rishabh.cryptopulse.dto;

import java.math.BigDecimal;

public record CryptoPriceResponse(
        String coinId,
        String symbol,
        BigDecimal priceUsd,
        BigDecimal change24hPercent,
        BigDecimal marketCapUsd
) {}
