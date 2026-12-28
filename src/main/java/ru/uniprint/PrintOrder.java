package ru.uniprint;

public record PrintOrder(
        PrintType type,
        int pages,
        CustomerType customer,
        boolean urgent,
        boolean delivery,
        double total) {
}