# Project conventions

- Keep the project single-module with Java 21 and the Gradle Wrapper.
- Use immutable records for order data and `BigDecimal` for monetary amounts. Construct decimal constants from strings and use `compareTo` for monetary thresholds.
- Keep pricing rules in `OrderPricingService` and use deterministic JUnit 5 tests under `src/test/java`.
- Run `./gradlew test` after changes. Check the XML in `build/test-results/test/` for actual test counts.
- Document business-rule changes in README.md.
