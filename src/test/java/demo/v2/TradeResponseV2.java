package demo.v2;

public record TradeResponseV2(Long id, String symbol, String side,
                              int quantity, String unitPrice, String status) {}
