package com.gabriel.SpringEcom.exceptions;

public class OrderCreationException extends RuntimeException {
    public OrderCreationException(Throwable cause) {
        super("Não foi possível concluir a criação do pedido.", cause);
    }
}
