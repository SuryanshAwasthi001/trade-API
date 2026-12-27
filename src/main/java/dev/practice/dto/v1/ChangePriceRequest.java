package dev.practice.dto.v1;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ChangePriceRequest(
        @NotNull @Positive @Digits(integer = 15, fraction = 4) BigDecimal price
) {}
