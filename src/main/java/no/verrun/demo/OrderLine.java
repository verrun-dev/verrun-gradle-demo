package no.verrun.demo;

import java.math.BigDecimal;
import java.util.Objects;

public record OrderLine(String productName, BigDecimal unitPrice, int quantity) {
    public OrderLine {
        Objects.requireNonNull(productName, "productName");
        Objects.requireNonNull(unitPrice, "unitPrice");
        if (unitPrice.signum() < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }
}
