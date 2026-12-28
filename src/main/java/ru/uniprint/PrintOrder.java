package ru.uniprint;

public record PrintOrder(
        String type,
        int pages,
        String customer,
        boolean urgent,
        boolean delivery,
        double total) {
}