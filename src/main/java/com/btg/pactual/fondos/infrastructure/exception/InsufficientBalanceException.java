package com.btg.pactual.fondos.infrastructure.exception;

public class InsufficientBalanceException extends BusinessException {
    public InsufficientBalanceException(String fundName) {
        super(String.format("No tiene saldo disponible para vincularse al fondo %s", fundName));
    }
}
