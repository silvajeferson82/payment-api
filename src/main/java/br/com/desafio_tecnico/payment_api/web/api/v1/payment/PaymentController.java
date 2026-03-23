package br.com.desafio_tecnico.payment_api.web.api.v1.payment;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import br.com.desafio_tecnico.payment_api.application.payment.PaymentService;
import br.com.desafio_tecnico.payment_api.domain.payment.PaymentStatus;
import br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto.CreatePaymentRequest;
import br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto.PaymentResponse;
import br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto.UpdatePaymentStatusRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1/payments")
@Tag(name = "Payments", description = "Operações de pagamentos")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @Operation(summary = "Criar pagamento", description = "Recebe e persiste um novo pagamento")
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody CreatePaymentRequest request) {
        PaymentResponse response = paymentService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Atualizar status", description = "Atualiza o status de um pagamento existente")
    public ResponseEntity<PaymentResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePaymentStatusRequest request
    ) {
        PaymentResponse response = paymentService.updateStatus(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Listar pagamentos", description = "Lista pagamentos com filtros opcionais")
    public ResponseEntity<List<PaymentResponse>> list(
            @RequestParam(required = false) Integer debtCode,
            @RequestParam(required = false) String payerDocument,
            @RequestParam(required = false) PaymentStatus status
    ) {
        List<PaymentResponse> payments = paymentService.list(debtCode, payerDocument, status);
        return ResponseEntity.ok(payments);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir logicamente", description = "Realiza exclusão lógica de um pagamento")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        paymentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
