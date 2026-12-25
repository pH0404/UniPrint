package ru.uniprint;

import java.math.BigDecimal;

final class PriceCalculator {
    private static final int URGENT_KOPECKS = 10_000;
    private static final int DELIVERY_KOPECKS = 20_000;

    private PriceCalculator() {}

    static BigDecimal total(PrintRequest request) {
        int printing = request.pages() * request.type().kopecksPerPage;
        int discount = printing * request.customer().discountPercent / 100;
        int extras = (request.urgent() ? URGENT_KOPECKS : 0)
                + (request.delivery() ? DELIVERY_KOPECKS : 0);
        return BigDecimal.valueOf(printing - discount + extras, 2);
    }
}
