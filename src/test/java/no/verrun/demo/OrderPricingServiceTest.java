package no.verrun.demo;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.fail;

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

    @Test
    void thresholdConstructorExists() {
        constructor();
    }

    @Test
    void noArgConstructorKeepsDefaultThreshold() {
        var defaultService = new OrderPricingService();
        var below = defaultService.calculate(new Order(List.of(line("Bag", "499.99", 1))));
        var exact = defaultService.calculate(new Order(List.of(line("Bag", "500.00", 1))));
        assertEquals(new BigDecimal("79.00"), below.shipping());
        assertEquals(new BigDecimal("578.99"), below.total());
        assertEquals(new BigDecimal("0.00"), exact.shipping());
        assertEquals(new BigDecimal("500.00"), exact.total());
    }

    @Test
    void customThresholdChargesShippingAtFiveHundred() throws Exception {
        var pricing = priceWith("600", "500.00");
        assertEquals(new BigDecimal("79.00"), pricing.shipping(), "[F001 regression] 500.00 is below threshold 600");
        assertEquals(new BigDecimal("579.00"), pricing.total(), "[F001 regression] total includes shipping");
    }

    @Test
    void customThresholdShipsFreeAtExactThreshold() throws Exception {
        var exact = priceWith("600", "600.00");
        assertEquals(new BigDecimal("0.00"), exact.shipping(), "[F001 regression] 600.00 meets threshold 600");
        assertEquals(new BigDecimal("600.00"), exact.total(), "[F001 regression] free shipping total");
        var below = priceWith("600", "599.99");
        assertEquals(new BigDecimal("79.00"), below.shipping(), "[F001 regression] 599.99 is below threshold 600");
    }

    @Test
    void thresholdScaleDoesNotMatter() throws Exception {
        for (String subtotal : List.of("599.99", "600.00", "600.01")) {
            var plain = priceWith("600", subtotal);
            var scaled = priceWith("600.00", subtotal);
            assertEquals(plain, scaled, "[F001 regression] threshold scale must not matter at " + subtotal);
        }
    }

    @Test
    void zeroThresholdAlwaysShipsFree() throws Exception {
        var pricing = priceWith("0", "0.01");
        assertEquals(new BigDecimal("0.00"), pricing.shipping(), "[F001 regression] zero threshold means free shipping");
    }

    @Test
    void rejectsNullThreshold() throws Exception {
        var ctor = constructor();
        var ex = assertThrows(java.lang.reflect.InvocationTargetException.class, () -> ctor.newInstance((Object) null));
        assertInstanceOf(NullPointerException.class, ex.getCause(), "[F001 regression] null threshold must be rejected");
    }

    @Test
    void rejectsNegativeThreshold() throws Exception {
        var ctor = constructor();
        var ex = assertThrows(java.lang.reflect.InvocationTargetException.class,
                () -> ctor.newInstance(new BigDecimal("-0.01")));
        assertInstanceOf(IllegalArgumentException.class, ex.getCause(),
                "[F001 regression] negative threshold must be rejected");
    }

    private static java.lang.reflect.Constructor<OrderPricingService> constructor() {
        try {
            return OrderPricingService.class.getConstructor(BigDecimal.class);
        } catch (NoSuchMethodException e) {
            return fail("[F001 regression] OrderPricingService(BigDecimal) constructor is missing");
        }
    }

    private static OrderPricingService serviceWith(String threshold) throws Exception {
        return constructor().newInstance(new BigDecimal(threshold));
    }

    private static OrderPricingService.Pricing priceWith(String threshold, String unitPrice) throws Exception {
        return serviceWith(threshold).calculate(new Order(List.of(line("Bag", unitPrice, 1))));
    }

    private OrderPricingService.Pricing price(OrderLine... lines) {
        return service.calculate(new Order(List.of(lines)));
    }

    private static OrderLine line(String name, String unitPrice, int quantity) {
        return new OrderLine(name, new BigDecimal(unitPrice), quantity);
    }
}
