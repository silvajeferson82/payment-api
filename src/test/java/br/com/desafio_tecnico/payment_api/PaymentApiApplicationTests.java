package br.com.desafio_tecnico.payment_api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import br.com.desafio_tecnico.payment_api.repository.payment.PaymentRepository;

@SpringBootTest
class PaymentApiApplicationTests {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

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

}
