package br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import br.com.desafio_tecnico.payment_api.domain.payment.PaymentMethod;
import br.com.desafio_tecnico.payment_api.domain.payment.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

public record PaymentResponse(
        UUID id,
        Integer debtCode,
        String payerDocument,
        PaymentMethod paymentMethod,
        String cardNumber,
        BigDecimal amount,
        PaymentStatus status,
        Boolean deleted,
        @JsonProperty("created_at") LocalDateTime createdAt,
        @JsonProperty("updated_at") LocalDateTime updatedAt,
        @JsonProperty("deleted_at") LocalDateTime deletedAt
) {
}
