package br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto;

import br.com.desafio_tecnico.payment_api.domain.payment.PaymentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdatePaymentStatusRequest(@NotNull PaymentStatus status) {
}
