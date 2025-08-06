package www.test.com.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "credits", indexes = {
    @Index(name = "idx_credits_pledge_number", columnList = "pledge_number", unique = true),
    @Index(name = "idx_credits_customer_id", columnList = "customer_id"),
    @Index(name = "idx_credits_deleted", columnList = "is_deleted"),
    @Index(name = "idx_credits_application_date", columnList = "application_date"),
    @Index(name = "idx_credits_year", columnList = "year"),
    @Index(name = "idx_credits_deleted_customer", columnList = "is_deleted, customer_id"),
    @Index(name = "idx_credits_deleted_date", columnList = "is_deleted, application_date"),
    @Index(name = "idx_credits_amount_range", columnList = "amount")
})
public class Credit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private LocalDate applicationDate;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal amount; // Kredit məbləği (rəqəmlə)
    
    @Column(length = 500)
    private String amountInWords; // Kredit məbləği (yazı ilə)
    
    @Column(precision = 5, scale = 2)
    private BigDecimal interestRate; // Faiz dərəcəsi
    
    private Integer durationInMonths; // Kredit müddəti (rəqəmlə)
    
    @Column(length = 500)
    private String durationInWords; // Kredit müddəti (yazı ilə)
    
    @Column(unique = true)
    private String pledgeNumber; // Girov biletinin nömrəsi
    
    @Column(precision = 10, scale = 2)
    private BigDecimal pledgeAmount; // Girov biletinə uyğun kredit məbləği
    
    @JsonIgnoreProperties("credits")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id")
    private Customer customer;
    
    @OneToOne(mappedBy = "credit", cascade = CascadeType.ALL, orphanRemoval = true)
    private Pledge pledge;
    
    @Column(name = "year")
    private String year; // 2025-ci il

    @Column(name = "is_deleted")
    private boolean deleted;
} 