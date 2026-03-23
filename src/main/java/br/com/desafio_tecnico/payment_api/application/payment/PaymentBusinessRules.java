package br.com.desafio_tecnico.payment_api.application.payment;

import br.com.desafio_tecnico.payment_api.domain.payment.PaymentStatus;
import br.com.desafio_tecnico.payment_api.exception.InvalidPaymentStatusTransitionException;
import br.com.desafio_tecnico.payment_api.exception.PaymentDeletionNotAllowedException;

public final class PaymentBusinessRules {

    private PaymentBusinessRules() {
    }

    public static void validateStatusTransition(PaymentStatus currentStatus, PaymentStatus targetStatus) {
        if (currentStatus == PaymentStatus.INACTIVE) {
            throw new InvalidPaymentStatusTransitionException(currentStatus, targetStatus);
        }

        if (currentStatus == PaymentStatus.PROCESSED_SUCCESS && targetStatus != PaymentStatus.PROCESSED_SUCCESS) {
            throw new InvalidPaymentStatusTransitionException(currentStatus, targetStatus);
        }

        if (currentStatus == PaymentStatus.PROCESSED_FAILURE && targetStatus != PaymentStatus.PENDING_PROCESSING) {
            throw new InvalidPaymentStatusTransitionException(currentStatus, targetStatus);
        }

        if (currentStatus == PaymentStatus.PENDING_PROCESSING
                && targetStatus != PaymentStatus.PROCESSED_SUCCESS
                && targetStatus != PaymentStatus.PROCESSED_FAILURE) {
            throw new InvalidPaymentStatusTransitionException(currentStatus, targetStatus);
        }
    }

    public static void validateDeletionAllowed(PaymentStatus currentStatus) {
        if (currentStatus != PaymentStatus.PENDING_PROCESSING) {
            throw new PaymentDeletionNotAllowedException(currentStatus);
        }
    }
}
