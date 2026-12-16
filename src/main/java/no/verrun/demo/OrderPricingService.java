package no.verrun.demo;

import java.math.BigDecimal;

public final class OrderPricingService {
    private static final BigDecimal SHIPPING = new BigDecimal("79.00");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("500.00");

    public Pricing calculate(Order order) {
        BigDecimal subtotal = order.lines().stream()
                .map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal shipping = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO.setScale(SHIPPING.scale())
                : SHIPPING;
        return new Pricing(subtotal, shipping, subtotal.add(shipping));
    }

    public record Pricing(BigDecimal subtotal, BigDecimal shipping, BigDecimal total) {}
}
