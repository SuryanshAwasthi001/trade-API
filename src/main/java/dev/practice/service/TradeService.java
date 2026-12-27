package dev.practice.service;

import dev.practice.entity.Trade;
import dev.practice.exception.TradeNotFound;
import dev.practice.repository.TradeRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TradeService {
    private final TradeRepository trades;

    public TradeService(TradeRepository trades) {
        this.trades = trades;
    }

    @Transactional
    public Trade book(BookTrade in) {
        Trade trade = new Trade(in.symbol(), in.side(), in.quantity(), in.price());
        return trades.save(trade);
    }

    @Transactional(readOnly = true)
    public Trade get(long id) {
        return find(id);
    }

    @Transactional
    public Trade amend(long id, BigDecimal price) {
        Trade trade = find(id);
        trade.changePrice(price);
        return trade;
    }

    @Transactional
    public void cancel(long id) {
        find(id).cancel();
    }

    private Trade find(long id) {
        return trades.findById(id).orElseThrow(() -> new TradeNotFound(id));
    }
}
