package com.btg.pactual.fondos.infrastructure.exception;

public class DuplicateSubscriptionException extends BusinessException {
    public DuplicateSubscriptionException(String fundName) {
        super(String.format("Ya está suscrito al fondo %s", fundName));
    }
}
