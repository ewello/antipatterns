package ru.uniprint;

public enum CustomerType {
    STUDENT(0.10),
    STAFF(0.0),
    LECTOR(0.15);

    private final double discountRate;

    CustomerType(double discountRate) {
        this.discountRate = discountRate;
    }

    public double discountRate() {
        return discountRate;
    }

    public static CustomerType parse(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Категория не может быть null");
        }
        return switch (value) {
            case "STUDENT" -> STUDENT;
            case "STAFF" -> STAFF;
            case "LECTOR" -> LECTOR;
            default -> throw new IllegalArgumentException("Недопустимая категория: " + value);
        };
    }
}