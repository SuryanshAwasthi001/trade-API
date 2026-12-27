package dev.practice.dto.v1;

import java.math.BigDecimal;

public record TradeResponse(Long id, String symbol, String side,
                            int quantity, BigDecimal price, String status) {}
