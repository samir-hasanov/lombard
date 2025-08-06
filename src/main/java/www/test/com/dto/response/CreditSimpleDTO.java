package www.test.com.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CreditSimpleDTO {
    private Long id;
    private BigDecimal amount;
    private String year;
    private String personName;
    // Only essential fields (no nested relationships)

}
