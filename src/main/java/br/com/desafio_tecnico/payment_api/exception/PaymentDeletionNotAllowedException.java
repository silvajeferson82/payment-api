package br.com.desafio_tecnico.payment_api.exception;

import br.com.desafio_tecnico.payment_api.domain.payment.PaymentStatus;

public class PaymentDeletionNotAllowedException extends RuntimeException {
    public PaymentDeletionNotAllowedException(PaymentStatus currentStatus) {
        super("Payment cannot be logically deleted when status is " + currentStatus);
    }
}
