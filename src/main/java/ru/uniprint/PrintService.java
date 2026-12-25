package ru.uniprint;

import java.util.ArrayList;
import java.util.List;

public class PrintService {
    public static List<String> history = new ArrayList<>();

    public String submit(
            String type,
            int pages,
            String customer,
            boolean urgent,
            boolean delivery) {
        PrintRequest request = PrintRequest.parse(type, pages, customer, urgent, delivery);
        double total = 0;

        if (request.type() == PrintRequest.Type.BW) {
            total = pages * 5;
            if (request.customer() == PrintRequest.Customer.STUDENT) {
                total = total - total * 0.1;
            }
            if (urgent) {
                total += 100;
            }
            if (delivery) {
                total += 200;
            }
        } else {
            total = pages * 15;
            if (urgent) {
                total += 100;
            }
            if (request.customer() == PrintRequest.Customer.STUDENT) {
                total = total - total * 0.1;
            }
            if (delivery) {
                total += 200;
            }
        }

        String order = type + ";" + pages
                + ";" + customer + ";" + total;
        history.add(order);

        System.out.println("Order created");
        System.out.println("Price: " + total);

        return "OK:" + total;
    }

    public void printReport() {
        for (String order : history) {
            System.out.println(order);
        }
    }

    public void clearHistory() {
        history.clear();
    }
}
