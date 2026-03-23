package br.com.desafio_tecnico.payment_api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import br.com.desafio_tecnico.payment_api.repository.payment.PaymentRepository;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentApiApplicationTests {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
        assertThat(paymentRepository).isNotNull();
    }

    @Test
    void paymentTableMustExist() {
        Integer tablesFound = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'PAYMENTS'",
                Integer.class
        );

        assertThat(tablesFound).isNotNull();
        assertThat(tablesFound).isEqualTo(1);
    }

    @Test
    void openApiEndpointMustBeAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }

}
