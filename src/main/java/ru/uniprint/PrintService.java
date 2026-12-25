package ru.uniprint;

import java.util.List;
import java.util.Objects;

public class PrintService {
    private final OrderRepository repository;

    public PrintService() {
        this(new InMemoryOrderRepository());
    }

    public PrintService(OrderRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    /** Returns OK:amount only after saving. Invalid input raises IllegalArgumentException. */
    public String submit(
            String type,
            int pages,
            String customer,
            boolean urgent,
            boolean delivery) {
        PrintRequest request = PrintRequest.parse(type, pages, customer, urgent, delivery);
        var total = PriceCalculator.total(request);
        repository.save(new PrintOrder(request, total));
        return "OK:" + total.toPlainString();
    }

    public List<PrintOrder> history() {
        return repository.findAll();
    }

    public void clearHistory() {
        repository.clear();
    }
}
