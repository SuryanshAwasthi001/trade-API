package dev.practice.business;

import java.math.BigDecimal;

public final class TradeRules {
    private TradeRules() {}

    public static void checkBooking(String symbol, int quantity, BigDecimal price) {
        if (symbol == null || symbol.isBlank() || symbol.length() > 12) {
            throw new InvalidTrade("Symbol must contain 1 to 12 characters");
        }
        if (quantity <= 0) throw new InvalidTrade("Quantity must be positive");
        checkPrice(price);
    }

    public static void checkAmendment(boolean cancelled, BigDecimal price) {
        if (cancelled) throw new CancelledTrade();
        checkPrice(price);
    }

    private static void checkPrice(BigDecimal price) {
        if (price == null || price.signum() <= 0 || price.scale() > 4
                || price.precision() - price.scale() > 15) {
            throw new InvalidTrade("Expected a positive price that fits DECIMAL(19,4)");
        }
    }

    public static final class CancelledTrade extends RuntimeException {}

    public static final class InvalidTrade extends RuntimeException {
        public InvalidTrade(String message) { super(message); }
    }
}
