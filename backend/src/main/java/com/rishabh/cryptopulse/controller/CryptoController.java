package com.rishabh.cryptopulse.controller;

import com.rishabh.cryptopulse.dto.CryptoPriceResponse;
import com.rishabh.cryptopulse.dto.CryptoTrendResponse;
import com.rishabh.cryptopulse.service.CryptoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/crypto")
@RequiredArgsConstructor
public class CryptoController {

    private final CryptoService cryptoService;

    @GetMapping("/{coinId}/price")
    public CryptoPriceResponse getPrice(@PathVariable String coinId) {
        return cryptoService.getPrice(coinId);
    }

    @GetMapping("/{coinId}/trend")
    public CryptoTrendResponse getTrend(@PathVariable String coinId,
                                         @RequestParam(defaultValue = "7") int days) {
        return cryptoService.getTrend(coinId, days);
    }
}
