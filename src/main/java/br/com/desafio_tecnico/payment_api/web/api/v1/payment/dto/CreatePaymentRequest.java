package br.com.desafio_tecnico.payment_api.web.api.v1.payment.dto;

import java.math.BigDecimal;

import br.com.desafio_tecnico.payment_api.domain.payment.PaymentMethod;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreatePaymentRequest(
        @NotNull Integer debtCode,
        @NotBlank @Size(max = 14) String payerDocument,
        @NotNull PaymentMethod paymentMethod,
        @Size(max = 19) String cardNumber,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) @Digits(integer = 17, fraction = 2) BigDecimal amount
) {

    @AssertTrue(message = "payerDocument must be a valid CPF or CNPJ")
    public boolean hasValidPayerDocument() {
        if (payerDocument == null || payerDocument.isBlank()) {
            return true;
        }

        String digits = onlyDigits(payerDocument);
        if (digits.length() == 11) {
            return isValidCpf(digits);
        }
        if (digits.length() == 14) {
            return isValidCnpj(digits);
        }
        return false;
    }

    @AssertTrue(message = "cardNumber is required for credit or debit card payments")
    public boolean hasCardNumberWhenRequired() {
        if (paymentMethod == PaymentMethod.CREDIT_CARD || paymentMethod == PaymentMethod.DEBIT_CARD) {
            return cardNumber != null && !cardNumber.isBlank();
        }
        return true;
    }

    @AssertTrue(message = "cardNumber must be valid for credit or debit card payments")
    public boolean hasValidCardNumberFormat() {
        if (paymentMethod != PaymentMethod.CREDIT_CARD && paymentMethod != PaymentMethod.DEBIT_CARD) {
            return true;
        }
        if (cardNumber == null || cardNumber.isBlank()) {
            return true;
        }

        String digits = onlyDigits(cardNumber);
        if (digits.length() < 13 || digits.length() > 19) {
            return false;
        }
        return passesLuhn(digits);
    }

    private static String onlyDigits(String value) {
        return value.replaceAll("\\D", "");
    }

    private static boolean isValidCpf(String cpf) {
        if (hasRepeatedDigits(cpf)) {
            return false;
        }
        int digit1 = calculateDigit(cpf, 10, 9);
        int digit2 = calculateDigit(cpf, 11, 10);
        return cpf.equals(cpf.substring(0, 9) + digit1 + digit2);
    }

    private static boolean isValidCnpj(String cnpj) {
        if (hasRepeatedDigits(cnpj)) {
            return false;
        }
        int digit1 = calculateCnpjDigit(cnpj.substring(0, 12));
        int digit2 = calculateCnpjDigit(cnpj.substring(0, 12) + digit1);
        return cnpj.equals(cnpj.substring(0, 12) + digit1 + digit2);
    }

    private static int calculateDigit(String value, int weightStart, int baseLength) {
        int sum = 0;
        int weight = weightStart;
        for (int i = 0; i < baseLength; i++) {
            sum += Character.getNumericValue(value.charAt(i)) * weight--;
        }
        int remainder = 11 - (sum % 11);
        return remainder > 9 ? 0 : remainder;
    }

    private static int calculateCnpjDigit(String base) {
        int[] weights = base.length() == 12
                ? new int[]{5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2}
                : new int[]{6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

        int sum = 0;
        for (int i = 0; i < base.length(); i++) {
            sum += Character.getNumericValue(base.charAt(i)) * weights[i];
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }

    private static boolean passesLuhn(String digits) {
        int sum = 0;
        boolean doubleDigit = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(digits.charAt(i));
            if (doubleDigit) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleDigit = !doubleDigit;
        }
        return sum % 10 == 0;
    }

    private static boolean hasRepeatedDigits(String value) {
        return value.chars().distinct().count() == 1;
    }
}
