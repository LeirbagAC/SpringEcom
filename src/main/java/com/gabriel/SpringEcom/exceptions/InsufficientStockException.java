package com.gabriel.SpringEcom.exceptions;

import lombok.Getter;

@Getter
public class InsufficientStockException extends DomainException {
    private final String productName;
    private final int currentStock;
    private final int requested;

    public InsufficientStockException(String productName, int currentStock, int requested) {
        super("Estoque insuficiente para o produto '%s'. Estoque atual: %d, quantidade solicitada: %d."
                .formatted(productName, currentStock, requested));
        this.productName = productName;
        this.currentStock = currentStock;
        this.requested = requested;
    }
}