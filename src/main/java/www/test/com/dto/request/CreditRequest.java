package www.test.com.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditRequest {

    @NotNull(message = "Application date cannot be null")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate applicationDate;

    @NotNull(message = "Amount cannot be null")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Amount in words cannot be blank")
    @Size(max = 500, message = "Amount in words must be less than 500 characters")
    private String amountInWords;

    @NotNull(message = "Interest rate cannot be null")
    @DecimalMin(value = "0.01", message = "Interest rate must be greater than 0")
    @DecimalMax(value = "100.00", message = "Interest rate must be less than or equal to 100")
    private BigDecimal interestRate;

    @NotNull(message = "Duration in months cannot be null")
    @Min(value = 1, message = "Duration must be at least 1 month")
    private Integer durationInMonths;

    @NotBlank(message = "Duration in words cannot be blank")
    @Size(max = 500, message = "Duration in words must be less than 500 characters")
    private String durationInWords;

    @NotBlank(message = "Pledge number cannot be blank")
    private String pledgeNumber;

    @NotNull(message = "Pledge amount cannot be null")
    @DecimalMin(value = "0.01", message = "Pledge amount must be greater than 0")
    private BigDecimal pledgeAmount;

    @NotNull(message = "Customer ID cannot be null")
    private Long customerId;

    @NotBlank(message = "Year cannot be blank")
    @Pattern(regexp = "^\\d{4}(-ci il)?$", message = "Year must be in format 'YYYY' or 'YYYY-ci il'")
    private String year;
}
