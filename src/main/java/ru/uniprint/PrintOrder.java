package ru.uniprint;

import java.math.BigDecimal;

public record PrintOrder(PrintRequest request, BigDecimal total) {}
