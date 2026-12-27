package dev.practice.entity;

import dev.practice.business.TradeRules;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "trades")
public class Trade {
    public enum Side { BUY, SELL }
    public enum Status { BOOKED, CANCELLED }

    @Id @GeneratedValue
    private Long id;

    @Version
    private long rowVersion;

    @Column(nullable = false, length = 12)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Side side;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.BOOKED;

    protected Trade() {} // JPA

    public Trade(String symbol, Side side, int quantity, BigDecimal price) {
        TradeRules.checkBooking(symbol, quantity, price);
        this.symbol = symbol;
        this.side = Objects.requireNonNull(side);
        this.quantity = quantity;
        this.price = price;
    }

    public void changePrice(BigDecimal next) {
        TradeRules.checkAmendment(status == Status.CANCELLED, next);
        price = next;
    }

    public void cancel() {
        status = Status.CANCELLED;
    }

    public Long getId() { return id; }
    public String getSymbol() { return symbol; }
    public Side getSide() { return side; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPrice() { return price; }
    public Status getStatus() { return status; }
}
