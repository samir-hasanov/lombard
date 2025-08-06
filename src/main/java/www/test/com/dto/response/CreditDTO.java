package www.test.com.dto.response;

import lombok.Builder;
import lombok.Data;
import www.test.com.dto.response.CustomerDTO;
import www.test.com.dto.response.PledgeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class CreditDTO {
    private Long id;
    private LocalDate applicationDate;
    private BigDecimal amount;
    private String amountInWords;
    private BigDecimal interestRate;
    private Integer durationInMonths;
    private String durationInWords;
    private String pledgeNumber;
    private BigDecimal pledgeAmount;
    private CustomerDTO customer;
    private PledgeDTO pledge;
    private String year;
}


