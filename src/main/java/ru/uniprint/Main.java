package ru.uniprint;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        Path file = Path.of(args.length == 0 ? "orders.csv" : args[0]);
        PrintService service = new PrintService(new FileOrderRepository(file));
        System.out.println(service.submit("BW", 10, "STAFF", false, false));
        System.out.println(service.submit("COLOR", 10, "STAFF", false, true));
        System.out.println("Report:");
        for (PrintOrder order : service.history()) {
            PrintRequest request = order.request();
            System.out.printf("%s;%d;%s;%s%n", request.type(), request.pages(),
                    request.customer(), order.total().toPlainString());
        }
    }
}
