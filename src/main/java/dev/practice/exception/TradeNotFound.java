package dev.practice.exception;

public final class TradeNotFound extends RuntimeException {
    public TradeNotFound(long id) {
        super("Trade " + id + " was not found");
    }
}
