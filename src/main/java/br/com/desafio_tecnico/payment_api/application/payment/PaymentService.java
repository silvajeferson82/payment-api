package br.com.desafio_tecnico.payment_api.application.payment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.desafio_tecnico.payment_api.domain.payment.Payment;
import br.com.desafio_tecnico.payment_api.domain.payment.PaymentStatus;
import br.com.desafio_tecnico.payment_api.exception.PaymentNotFoundException;
import br.com.desafio_tecnico.payment_api.repository.payment.PaymentRepository;
import br.com.desafio_tecnico.payment_api.repository.payment.PaymentSpecifications;
import br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto.CreatePaymentRequest;
import br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto.PaymentResponse;
import br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto.UpdatePaymentStatusRequest;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public PaymentResponse create(CreatePaymentRequest request) {
        Payment payment = new Payment();
        payment.setDebtCode(request.debtCode());
        payment.setPayerDocument(normalizeDigits(request.payerDocument()));
        payment.setPaymentMethod(request.paymentMethod());
        payment.setCardNumber(normalizeNullableDigits(request.cardNumber()));
        payment.setAmount(request.amount());
        payment.setStatus(PaymentStatus.PENDING_PROCESSING);
        payment.setDeleted(Boolean.FALSE);

        Payment savedPayment = paymentRepository.save(payment);
        return toResponse(savedPayment);
    }

    @Transactional
    public PaymentResponse updateStatus(UUID id, UpdatePaymentStatusRequest request) {
        Payment payment = paymentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));

        PaymentBusinessRules.validateStatusTransition(payment.getStatus(), request.status());
        payment.setStatus(request.status());
        Payment updatedPayment = paymentRepository.save(payment);
        return toResponse(updatedPayment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> list(Integer debtCode, String payerDocument, PaymentStatus status) {
        String normalizedDocument = normalizeNullableDigits(payerDocument);
        Specification<Payment> specification = PaymentSpecifications.hasDebtCode(debtCode)
                .and(PaymentSpecifications.hasPayerDocument(normalizedDocument))
                .and(PaymentSpecifications.hasStatus(status));

        return paymentRepository.findAll(specification).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void delete(UUID id) {
        Payment payment = paymentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));

        PaymentBusinessRules.validateDeletionAllowed(payment.getStatus());
        payment.setDeleted(Boolean.TRUE);
        payment.setDeletedAt(LocalDateTime.now());
        payment.setStatus(PaymentStatus.INACTIVE);
        paymentRepository.save(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getDebtCode(),
                payment.getPayerDocument(),
                payment.getPaymentMethod(),
                payment.getCardNumber(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getDeleted(),
                payment.getCreatedAt(),
                payment.getUpdatedAt(),
                payment.getDeletedAt()
        );
    }

    private String normalizeNullableDigits(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return normalizeDigits(value);
    }

    private String normalizeDigits(String value) {
        return value.replaceAll("\\D", "");
    }
}
