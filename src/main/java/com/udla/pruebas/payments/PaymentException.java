package com.udla.pruebas.payments;

public class PaymentException extends RuntimeException {
    private final int httpStatus;

    public PaymentException(String message, int httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public PaymentException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = -1;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
