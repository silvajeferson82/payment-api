package br.com.desafio_tecnico.payment_api.domain.payment;

public enum PaymentStatus {
    PENDING_PROCESSING("Pendente de Processamento"),
    PROCESSED_SUCCESS("Processado com Sucesso"),
    PROCESSED_FAILURE("Processado com Falha"),
    INACTIVE("Inativo");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
