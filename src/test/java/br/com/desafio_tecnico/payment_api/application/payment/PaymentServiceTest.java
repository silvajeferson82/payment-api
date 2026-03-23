package br.com.desafio_tecnico.payment_api.application.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

import br.com.desafio_tecnico.payment_api.domain.payment.Payment;
import br.com.desafio_tecnico.payment_api.domain.payment.PaymentMethod;
import br.com.desafio_tecnico.payment_api.domain.payment.PaymentStatus;
import br.com.desafio_tecnico.payment_api.exception.InvalidPaymentStatusTransitionException;
import br.com.desafio_tecnico.payment_api.exception.PaymentDeletionNotAllowedException;
import br.com.desafio_tecnico.payment_api.exception.PaymentNotFoundException;
import br.com.desafio_tecnico.payment_api.repository.payment.PaymentRepository;
import br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto.CreatePaymentRequest;
import br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto.PaymentResponse;
import br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto.UpdatePaymentStatusRequest;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void createShouldPersistPaymentWithInitialStatus() {
        CreatePaymentRequest request = new CreatePaymentRequest(
                1001,
                "123.456.789-01",
                PaymentMethod.PIX,
                null,
                new BigDecimal("150.00")
        );

        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            ReflectionTestUtils.setField(payment, "id", UUID.randomUUID());
            return payment;
        });

        PaymentResponse response = paymentService.create(request);

        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(paymentCaptor.capture());
        Payment savedPayment = paymentCaptor.getValue();

        assertThat(savedPayment.getStatus()).isEqualTo(PaymentStatus.PENDING_PROCESSING);
        assertThat(savedPayment.getDeleted()).isFalse();
        assertThat(savedPayment.getPayerDocument()).isEqualTo("12345678901");
        assertThat(response.id()).isNotNull();
        assertThat(response.status()).isEqualTo(PaymentStatus.PENDING_PROCESSING);
    }

    @Test
    void updateStatusShouldUpdateExistingPayment() {
        UUID paymentId = UUID.randomUUID();
        Payment payment = buildPayment(paymentId, PaymentStatus.PENDING_PROCESSING, Boolean.FALSE);
        UpdatePaymentStatusRequest request = new UpdatePaymentStatusRequest(PaymentStatus.PROCESSED_SUCCESS);

        when(paymentRepository.findByIdAndDeletedFalse(paymentId)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(payment);

        PaymentResponse response = paymentService.updateStatus(paymentId, request);

        assertThat(response.status()).isEqualTo(PaymentStatus.PROCESSED_SUCCESS);
        verify(paymentRepository).save(payment);
    }

    @Test
    void updateStatusShouldAllowFailureToPendingTransition() {
        UUID paymentId = UUID.randomUUID();
        Payment payment = buildPayment(paymentId, PaymentStatus.PROCESSED_FAILURE, Boolean.FALSE);
        UpdatePaymentStatusRequest request = new UpdatePaymentStatusRequest(PaymentStatus.PENDING_PROCESSING);

        when(paymentRepository.findByIdAndDeletedFalse(paymentId)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(payment);

        PaymentResponse response = paymentService.updateStatus(paymentId, request);

        assertThat(response.status()).isEqualTo(PaymentStatus.PENDING_PROCESSING);
        verify(paymentRepository).save(payment);
    }

    @Test
    void updateStatusShouldRejectTransitionFromSuccessToFailure() {
        UUID paymentId = UUID.randomUUID();
        Payment payment = buildPayment(paymentId, PaymentStatus.PROCESSED_SUCCESS, Boolean.FALSE);
        UpdatePaymentStatusRequest request = new UpdatePaymentStatusRequest(PaymentStatus.PROCESSED_FAILURE);

        when(paymentRepository.findByIdAndDeletedFalse(paymentId)).thenReturn(Optional.of(payment));

        assertThatThrownBy(() -> paymentService.updateStatus(paymentId, request))
                .isInstanceOf(InvalidPaymentStatusTransitionException.class);
    }

    @Test
    void updateStatusShouldRejectTransitionFromFailureToSuccess() {
        UUID paymentId = UUID.randomUUID();
        Payment payment = buildPayment(paymentId, PaymentStatus.PROCESSED_FAILURE, Boolean.FALSE);
        UpdatePaymentStatusRequest request = new UpdatePaymentStatusRequest(PaymentStatus.PROCESSED_SUCCESS);

        when(paymentRepository.findByIdAndDeletedFalse(paymentId)).thenReturn(Optional.of(payment));

        assertThatThrownBy(() -> paymentService.updateStatus(paymentId, request))
                .isInstanceOf(InvalidPaymentStatusTransitionException.class);
    }

    @Test
    void updateStatusShouldThrowWhenPaymentDoesNotExist() {
        UUID paymentId = UUID.randomUUID();
        when(paymentRepository.findByIdAndDeletedFalse(paymentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.updateStatus(paymentId, new UpdatePaymentStatusRequest(PaymentStatus.PROCESSED_FAILURE)))
                .isInstanceOf(PaymentNotFoundException.class);
    }

    @Test
    void listShouldReturnMappedPayments() {
        Payment payment = buildPayment(UUID.randomUUID(), PaymentStatus.PENDING_PROCESSING, Boolean.FALSE);
        when(paymentRepository.findAll(any(Specification.class))).thenReturn(List.of(payment));

        List<PaymentResponse> result = paymentService.list(1001, "12345678901", PaymentStatus.PENDING_PROCESSING);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(payment.getId());
        assertThat(result.get(0).status()).isEqualTo(PaymentStatus.PENDING_PROCESSING);
    }

    @Test
    void deleteShouldMarkPaymentAsInactiveAndDeleted() {
        UUID paymentId = UUID.randomUUID();
        Payment payment = buildPayment(paymentId, PaymentStatus.PENDING_PROCESSING, Boolean.FALSE);

        when(paymentRepository.findByIdAndDeletedFalse(paymentId)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(payment);

        paymentService.delete(paymentId);

        assertThat(payment.getDeleted()).isTrue();
        assertThat(payment.getDeletedAt()).isNotNull();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.INACTIVE);
        verify(paymentRepository).save(payment);
    }

    @Test
    void deleteShouldRejectWhenPaymentIsNotPending() {
        UUID paymentId = UUID.randomUUID();
        Payment payment = buildPayment(paymentId, PaymentStatus.PROCESSED_SUCCESS, Boolean.FALSE);
        when(paymentRepository.findByIdAndDeletedFalse(paymentId)).thenReturn(Optional.of(payment));

        assertThatThrownBy(() -> paymentService.delete(paymentId))
                .isInstanceOf(PaymentDeletionNotAllowedException.class);
    }

    private Payment buildPayment(UUID id, PaymentStatus status, Boolean deleted) {
        Payment payment = new Payment();
        ReflectionTestUtils.setField(payment, "id", id);
        payment.setDebtCode(1001);
        payment.setPayerDocument("12345678901");
        payment.setPaymentMethod(PaymentMethod.PIX);
        payment.setAmount(new BigDecimal("100.00"));
        payment.setStatus(status);
        payment.setDeleted(deleted);
        return payment;
    }
}
