package no.verrun.demo;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderPricingServiceTest {
    private final OrderPricingService service = new OrderPricingService();

    @Test
    void pricesOneLine() {
        assertEquals(new BigDecimal("42.50"), price(line("Notebook", "42.50", 1)).subtotal());
    }

    @Test
    void sumsMultipleLines() {
        var pricing = price(line("Notebook", "42.50", 1), line("Pen", "12.25", 2));
        assertEquals(new BigDecimal("67.00"), pricing.subtotal());
    }

    @Test
    void multipliesUnitPriceByQuantity() {
        assertEquals(new BigDecimal("37.50"), price(line("Pen", "12.50", 3)).subtotal());
    }

    @Test
    void rejectsNonPositiveQuantity() {
        assertThrows(IllegalArgumentException.class, () -> line("Pen", "12.50", 0));
        assertThrows(IllegalArgumentException.class, () -> line("Pen", "12.50", -1));
    }

    @Test
    void rejectsNegativeUnitPrice() {
        assertThrows(IllegalArgumentException.class, () -> line("Pen", "-0.01", 1));
    }

    @Test
    void rejectsEmptyOrder() {
        assertThrows(IllegalArgumentException.class, () -> new Order(List.of()));
    }

    @Test
    void chargesStandardShippingBelowThreshold() {
        assertEquals(new BigDecimal("79.00"), price(line("Bag", "499.99", 1)).shipping());
    }

    @Test
    void shipsForFreeAboveThreshold() {
        assertEquals(new BigDecimal("0.00"), price(line("Bag", "500.01", 1)).shipping());
    }

    @Test
    void shipsForFreeAtExactThreshold() {
        assertEquals(new BigDecimal("0.00"), price(line("Bag", "500.00", 1)).shipping());
    }

    @Test
    void addsShippingToSubtotal() {
        assertEquals(new BigDecimal("329.00"), price(line("Bag", "250.00", 1)).total());
    }

    private OrderPricingService.Pricing price(OrderLine... lines) {
        return service.calculate(new Order(List.of(lines)));
    }

    private static OrderLine line(String name, String unitPrice, int quantity) {
        return new OrderLine(name, new BigDecimal(unitPrice), quantity);
    }
}
