package www.test.com.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
@Data
@Builder
public class PledgeDTO {
    private Long id;
    private String description;
    private BigDecimal value;
    private String purity;
    private BigDecimal totalWeight;
    private BigDecimal inputWeight;
    private BigDecimal netWeight;
    private CreditSimpleDTO credit; // Use a simplified DTO instead of full Credit

}