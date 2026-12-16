package no.verrun.demo;

import java.util.List;

public record Order(List<OrderLine> lines) {
    public Order {
        lines = List.copyOf(lines);
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("An order cannot be empty");
        }
    }
}
