package www.test.com.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class CustomerDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String fatherName;
    private String idNumber;
    private LocalDate idIssueDate;
    private String idIssuingAuthority;
    private String registeredAddress;
    private String actualAddress;
    private List<String> phoneNumbers; // Lazy Loading problemi olmur artiq
    private Double actualExchangeRate;
    private String branchName;
    private LocalDate applicationDate;
//    private List<Credit> credits;
    // credits kolleksiyasını DTO-dan çıxardıq
}
