package br.com.desafio_tecnico.payment_api.repository.payment;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.desafio_tecnico.payment_api.domain.payment.Payment;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
}
