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
        if (type == null || (!type.equals("BW") && !type.equals("COLOR"))) {
            throw new IllegalArgumentException("Недопустимый тип печати: " + type);
        }
        if (customer == null || (!customer.equals("STUDENT") && !customer.equals("STAFF"))) {
            throw new IllegalArgumentException("Недопустимая категория: " + customer);
        }
        if (pages < 1 || pages > 500) {
            throw new IllegalArgumentException("Количество страниц должно быть от 1 до 500");
        }

        double tariff = type.equals("BW") ? 5 : 15;
        double printCost = pages * tariff;
        double discount = customer.equals("STUDENT") ? printCost * 0.1 : 0;
        double total = printCost - discount
                + (urgent ? 100 : 0)
                + (delivery ? 200 : 0);

        repository.save(new PrintOrder(type, pages, customer, urgent, delivery, total));

        return "OK:" + total;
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