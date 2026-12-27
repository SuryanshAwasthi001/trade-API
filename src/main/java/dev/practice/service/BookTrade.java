package dev.practice.service;

import dev.practice.entity.Trade;
import java.math.BigDecimal;

public record BookTrade(String symbol, Trade.Side side, int quantity, BigDecimal price) {}
