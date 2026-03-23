package br.com.desafio_tecnico.payment_api.web.api.v1.payment;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import br.com.desafio_tecnico.payment_api.application.payment.PaymentService;
import br.com.desafio_tecnico.payment_api.domain.payment.PaymentMethod;
import br.com.desafio_tecnico.payment_api.domain.payment.PaymentStatus;
import br.com.desafio_tecnico.payment_api.exception.InvalidPaymentStatusTransitionException;
import br.com.desafio_tecnico.payment_api.exception.PaymentDeletionNotAllowedException;
import br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto.PaymentResponse;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentService paymentService;

    @Test
    void createShouldReturnCreatedAndLocation() throws Exception {
        UUID id = UUID.randomUUID();
        PaymentResponse response = new PaymentResponse(
                id,
                1001,
                "12345678901",
                PaymentMethod.PIX,
                null,
                new BigDecimal("30.50"),
                PaymentStatus.PENDING_PROCESSING,
                false,
                null,
                null,
                null
        );

        when(paymentService.create(org.mockito.ArgumentMatchers.any())).thenReturn(response);

        mockMvc.perform(post("/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "debtCode": 1001,
                                  "payerDocument": "123.456.789-09",
                                  "paymentMethod": "PIX",
                                  "amount": 30.50
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/v1/payments/" + id))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.status").value("PENDING_PROCESSING"));
    }

    @Test
    void createShouldReturnBadRequestWhenCardNumberIsMissingForCreditCard() throws Exception {
        mockMvc.perform(post("/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "debtCode": 1001,
                                  "payerDocument": "12345678901",
                                  "paymentMethod": "CREDIT_CARD",
                                  "amount": 30.50
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createShouldReturnBadRequestWhenPayerDocumentIsInvalid() throws Exception {
        mockMvc.perform(post("/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "debtCode": 1001,
                                  "payerDocument": "11111111111",
                                  "paymentMethod": "PIX",
                                  "amount": 30.50
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createShouldReturnBadRequestWhenCardNumberIsInvalid() throws Exception {
        mockMvc.perform(post("/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "debtCode": 1001,
                                  "payerDocument": "12345678909",
                                  "paymentMethod": "CREDIT_CARD",
                                  "cardNumber": "1234",
                                  "amount": 30.50
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void updateStatusShouldReturnOk() throws Exception {
        UUID id = UUID.randomUUID();
        PaymentResponse response = new PaymentResponse(
                id,
                1001,
                "12345678901",
                PaymentMethod.PIX,
                null,
                new BigDecimal("30.50"),
                PaymentStatus.PROCESSED_SUCCESS,
                false,
                null,
                null,
                null
        );

        when(paymentService.updateStatus(eq(id), org.mockito.ArgumentMatchers.any())).thenReturn(response);

        mockMvc.perform(put("/v1/payments/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "PROCESSED_SUCCESS"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROCESSED_SUCCESS"));
    }

    @Test
    void updateStatusShouldReturnConflictWhenTransitionIsInvalid() throws Exception {
        UUID id = UUID.randomUUID();
        when(paymentService.updateStatus(eq(id), org.mockito.ArgumentMatchers.any()))
                .thenThrow(new InvalidPaymentStatusTransitionException(
                        PaymentStatus.PROCESSED_SUCCESS,
                        PaymentStatus.PROCESSED_FAILURE
                ));

        mockMvc.perform(put("/v1/payments/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "PROCESSED_FAILURE"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void listShouldReturnFilteredPayments() throws Exception {
        UUID id = UUID.randomUUID();
        PaymentResponse response = new PaymentResponse(
                id,
                1001,
                "12345678901",
                PaymentMethod.PIX,
                null,
                new BigDecimal("30.50"),
                PaymentStatus.PENDING_PROCESSING,
                false,
                null,
                null,
                null
        );

        when(paymentService.list(1001, "12345678901", PaymentStatus.PENDING_PROCESSING)).thenReturn(List.of(response));

        mockMvc.perform(get("/v1/payments")
                        .queryParam("debtCode", "1001")
                        .queryParam("payerDocument", "12345678901")
                        .queryParam("status", "PENDING_PROCESSING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()))
                .andExpect(jsonPath("$[0].debtCode").value(1001));
    }

    @Test
    void deleteShouldReturnNoContent() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing().when(paymentService).delete(id);

        mockMvc.perform(delete("/v1/payments/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteShouldReturnConflictWhenStatusIsNotPending() throws Exception {
        UUID id = UUID.randomUUID();
        org.mockito.Mockito.doThrow(new PaymentDeletionNotAllowedException(PaymentStatus.PROCESSED_SUCCESS))
                .when(paymentService).delete(id);

        mockMvc.perform(delete("/v1/payments/{id}", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
