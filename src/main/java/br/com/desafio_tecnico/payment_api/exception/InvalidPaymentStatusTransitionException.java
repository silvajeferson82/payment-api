package br.com.desafio_tecnico.payment_api.exception;

import br.com.desafio_tecnico.payment_api.domain.payment.PaymentStatus;

public class InvalidPaymentStatusTransitionException extends RuntimeException {
    public InvalidPaymentStatusTransitionException(PaymentStatus currentStatus, PaymentStatus targetStatus) {
        super("Invalid status transition from " + currentStatus + " to " + targetStatus);
    }
}
