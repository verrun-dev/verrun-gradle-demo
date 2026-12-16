package no.verrun.demo;

import java.math.BigDecimal;
import java.util.Objects;

public final class OrderPricingService {
    private static final BigDecimal SHIPPING = new BigDecimal("79.00");
    private static final BigDecimal DEFAULT_FREE_SHIPPING_THRESHOLD = new BigDecimal("500.00");

    private final BigDecimal freeShippingThreshold;

    public OrderPricingService() {
        this(DEFAULT_FREE_SHIPPING_THRESHOLD);
    }

    public OrderPricingService(BigDecimal freeShippingThreshold) {
        Objects.requireNonNull(freeShippingThreshold, "freeShippingThreshold");
        if (freeShippingThreshold.signum() < 0) {
            throw new IllegalArgumentException("freeShippingThreshold must not be negative");
        }
        this.freeShippingThreshold = freeShippingThreshold;
    }

    public Pricing calculate(Order order) {
        BigDecimal subtotal = order.lines().stream()
                .map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal shipping = subtotal.compareTo(freeShippingThreshold) >= 0
                ? BigDecimal.ZERO.setScale(SHIPPING.scale())
                : SHIPPING;
        return new Pricing(subtotal, shipping, subtotal.add(shipping));
    }

    public record Pricing(BigDecimal subtotal, BigDecimal shipping, BigDecimal total) {}
}
