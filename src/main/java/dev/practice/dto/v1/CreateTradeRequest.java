package dev.practice.dto.v1;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateTradeRequest(
        @NotBlank @Size(max = 12) String symbol,
        @NotNull @Pattern(regexp = "BUY|SELL") String side,
        @NotNull @Positive Integer quantity,
        @NotNull @Positive @Digits(integer = 15, fraction = 4) BigDecimal price
) {}
