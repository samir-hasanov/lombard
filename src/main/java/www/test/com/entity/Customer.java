package www.test.com.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "customers", indexes = {
    @Index(name = "idx_customers_id_number", columnList = "id_number", unique = true),
    @Index(name = "idx_customers_deleted", columnList = "is_deleted"),
    @Index(name = "idx_customers_application_date", columnList = "application_date"),
    @Index(name = "idx_customers_branch", columnList = "branch_name"),
    @Index(name = "idx_customers_deleted_app_date", columnList = "is_deleted, application_date")
})
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    private String fatherName;

    @Column(unique = true)
    private String idNumber; // AZE nömrəsi
    private LocalDate idIssueDate;
    private String idIssuingAuthority;

    private String registeredAddress;
    private String actualAddress;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "customer_phones", joinColumns = @JoinColumn(name = "customer_id"))
    @Column(name = "phone_number")
    private List<String> phoneNumbers = new ArrayList<>();

    private Double actualExchangeRate;

    @Column(name = "branch_name")
    private String branchName; // Filial (Bakı ş., Sahil qəs.)

    @JsonIgnore
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Credit> credits = new ArrayList<>();

    private LocalDate applicationDate; // Müraciət tarixi

    @Column(name = "is_deleted")
    private boolean deleted;

}