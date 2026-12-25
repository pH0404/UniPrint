package ru.uniprint;

public record PrintRequest(Type type, int pages, Customer customer, boolean urgent, boolean delivery) {
    public enum Type {
        BW(500), COLOR(1500);

        final int kopecksPerPage;

        Type(int kopecksPerPage) {
            this.kopecksPerPage = kopecksPerPage;
        }
    }

    public enum Customer {
        STUDENT(10), STAFF(0);

        final int discountPercent;

        Customer(int discountPercent) {
            this.discountPercent = discountPercent;
        }
    }

    public PrintRequest {
        if (type == null || customer == null) {
            throw new IllegalArgumentException("Укажите тип печати и категорию клиента");
        }
        if (pages < 1 || pages > 500) {
            throw new IllegalArgumentException("Допустимо от 1 до 500 страниц");
        }
    }

    static PrintRequest parse(String type, int pages, String customer, boolean urgent, boolean delivery) {
        if (type == null || customer == null) {
            throw new IllegalArgumentException("Укажите тип печати и категорию клиента");
        }
        return new PrintRequest(Type.valueOf(type), pages, Customer.valueOf(customer), urgent, delivery);
    }
}
