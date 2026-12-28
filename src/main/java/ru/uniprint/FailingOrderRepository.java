package ru.uniprint;

import java.util.List;

class FailingOrderRepository implements OrderRepository {
    @Override
    public void save(PrintOrder order) {
        throw new IllegalStateException("Имитация сбоя сохранения");
    }

    @Override
    public List<PrintOrder> findAll() {
        return List.of();
    }

    @Override
    public void clear() {

    }
}