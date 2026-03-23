package br.com.desafio_tecnico.payment_api.repository.payment;

import org.springframework.data.jpa.domain.Specification;

import br.com.desafio_tecnico.payment_api.domain.payment.Payment;
import br.com.desafio_tecnico.payment_api.domain.payment.PaymentStatus;

public final class PaymentSpecifications {

    private PaymentSpecifications() {
    }

    public static Specification<Payment> notDeleted() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.isFalse(root.get("deleted"));
    }

    public static Specification<Payment> hasDebtCode(Integer debtCode) {
        return (root, query, criteriaBuilder) -> {
            if (debtCode == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("debtCode"), debtCode);
        };
    }

    public static Specification<Payment> hasPayerDocument(String payerDocument) {
        return (root, query, criteriaBuilder) -> {
            if (payerDocument == null || payerDocument.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("payerDocument"), payerDocument);
        };
    }

    public static Specification<Payment> hasStatus(PaymentStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }
}
