package ru.uniprint;

public enum PrintType {
    BW(5),
    COLOR(15);

    private final double tariff;

    PrintType(double tariff) {
        this.tariff = tariff;
    }

    public double tariff() {
        return tariff;
    }

    public static PrintType parse(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Тип печати не может быть null");
        }
        return switch (value) {
            case "BW" -> BW;
            case "COLOR" -> COLOR;
            default -> throw new IllegalArgumentException("Недопустимый тип печати: " + value);
        };
    }
}