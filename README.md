# Verrun Gradle demo

A single-module Java 21 project for testing Verrun's Gradle onboarding.

## Order pricing

- An order contains at least one line. Each line has a product name, a non-negative unit price and a positive quantity.
- The subtotal is the sum of each unit price multiplied by its quantity. All monetary amounts are in NOK and use `BigDecimal`.
- Shipping costs NOK 79 for subtotals below the free-shipping threshold. At the threshold and above, shipping is free. The threshold is configurable and defaults to NOK 500.
- The total is the subtotal plus shipping.

## Build and test

Install JDK 21 and point `JAVA_HOME` at it. The included Gradle Wrapper downloads Gradle on first use if needed. On macOS, select JDK 21 with `export JAVA_HOME="$(/usr/libexec/java_home -v 21)"`.

```sh
./gradlew clean test
./gradlew test
./gradlew test --tests "no.verrun.demo.OrderPricingServiceTest"
./gradlew build
```

JUnit XML reports are written to `build/test-results/test/`.
