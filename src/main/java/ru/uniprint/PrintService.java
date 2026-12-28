package ru.uniprint;

import java.util.List;

public class PrintService {
    private final OrderRepository repository;

    public PrintService() {
        this(new InMemoryOrderRepository());
    }

    public PrintService(OrderRepository repository) {
        this.repository = repository;
    }

    public String submit(
            String type,
            int pages,
            String customer,
            boolean urgent,
            boolean delivery) {
        try {
            double total = 0;

            if (type.equals("BW")) {
                total = pages * 5;
                if (customer.equals("STUDENT")) {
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
                if (customer.equals("STUDENT")) {
                    total = total - total * 0.1;
                }
                if (delivery) {
                    total += 200;
                }
            }

            repository.save(new PrintOrder(type, pages, customer, urgent, delivery, total));

            System.out.println("Order created");
            System.out.println("Price: " + total);

            return "OK:" + total;
        } catch (Exception e) {
            return "OK";
        }
    }

    public List<PrintOrder> getOrders() {
        return repository.findAll();
    }

    public void printReport() {
        for (PrintOrder order : repository.findAll()) {
            System.out.println(order);
        }
    }

    public void clearHistory() {
        repository.clear();
    }
}