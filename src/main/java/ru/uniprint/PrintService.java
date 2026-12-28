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

    public String submit(String type, int pages, String customer,
                         boolean urgent, boolean delivery) {
        PrintType printType = PrintType.parse(type);
        CustomerType customerType = CustomerType.parse(customer);
        validatePages(pages);

        double total = calculateTotal(printType, pages, customerType, urgent, delivery);
        repository.save(new PrintOrder(printType, pages, customerType, urgent, delivery, total));
        return "OK:" + total;
    }

    private void validatePages(int pages) {
        if (pages < 1 || pages > 500) {
            throw new IllegalArgumentException("Количество страниц должно быть от 1 до 500");
        }
    }

    private double calculateTotal(PrintType type, int pages, CustomerType customer,
                                  boolean urgent, boolean delivery) {
        double printCost = pages * type.tariff();
        double discount = printCost * customer.discountRate();
        return printCost - discount
                + (urgent ? 100 : 0)
                + (delivery ? 200 : 0);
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