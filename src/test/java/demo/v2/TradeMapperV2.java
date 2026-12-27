package demo.v2;

import dev.practice.entity.Trade;

public final class TradeMapperV2 {
    private TradeMapperV2() {}

    public static TradeResponseV2 toResponse(Trade trade) {
        return new TradeResponseV2(trade.getId(), trade.getSymbol(), trade.getSide().name(),
                trade.getQuantity(), trade.getPrice().setScale(4).toPlainString(),
                trade.getStatus().name());
    }
}
