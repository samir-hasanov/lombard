package www.test.com.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record CreditContractsRequest(
        @NotBlank String pledgeNumber,
        @NotBlank BigDecimal amount,
        @NotBlank BigDecimal interestRate,
        @NotBlank String phoneNumbers,
        @NotBlank String url

) {
}
