package dev.practice;

import dev.practice.business.TradeRules;
import dev.practice.entity.Trade;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TradeRulesTest {
    @Test
    void cancellationIsFinalEvenWithoutSpringOrHttp() {
        var trade = new Trade("INFY", Trade.Side.BUY, 100, new BigDecimal("1500.25"));
        trade.cancel();
        trade.cancel();
        assertEquals(Trade.Status.CANCELLED, trade.getStatus());
        assertThrows(TradeRules.CancelledTrade.class,
                () -> trade.changePrice(new BigDecimal("1510.25")));
        assertEquals(new BigDecimal("1500.25"), trade.getPrice());
    }

    @Test
    void invalidPricesNeverReachTheDatabase() {
        var trade = new Trade("INFY", Trade.Side.SELL, 1, new BigDecimal("20.25"));
        for (String bad : new String[]{"0", "-10", "2.12345", "1000000000000000"}) {
            assertThrows(TradeRules.InvalidTrade.class,
                    () -> trade.changePrice(new BigDecimal(bad)));
        }
        assertEquals(new BigDecimal("20.25"), trade.getPrice());
    }
}
