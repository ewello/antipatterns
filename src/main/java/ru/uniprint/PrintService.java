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
            double tariff = type.equals("BW") ? 5 : 15;

            double printCost = pages * tariff;
            double discount = customer.equals("STUDENT") ? printCost * 0.1 : 0;
            double total = printCost - discount
                    + (urgent ? 100 : 0)
                    + (delivery ? 200 : 0);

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