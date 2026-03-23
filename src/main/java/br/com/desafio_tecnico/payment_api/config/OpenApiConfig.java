package br.com.desafio_tecnico.payment_api.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;

@OpenAPIDefinition(
        info = @Info(
                title = "Payment API",
                version = "v1",
                description = "API para recebimento e gerenciamento de pagamentos",
                license = @License(name = "Internal Use")
        )
)
public class OpenApiConfig {
}
