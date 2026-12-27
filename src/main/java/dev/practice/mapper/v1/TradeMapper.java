package dev.practice.mapper.v1;

import dev.practice.dto.v1.CreateTradeRequest;
import dev.practice.dto.v1.TradeResponse;
import dev.practice.entity.Trade;
import dev.practice.service.BookTrade;

public final class TradeMapper {
    private TradeMapper() {}

    public static BookTrade toCommand(CreateTradeRequest in) {
        return new BookTrade(in.symbol(), Trade.Side.valueOf(in.side()), in.quantity(), in.price());
    }

    public static TradeResponse toResponse(Trade trade) {
        return new TradeResponse(trade.getId(), trade.getSymbol(), trade.getSide().name(),
                trade.getQuantity(), trade.getPrice(), trade.getStatus().name());
    }
}
