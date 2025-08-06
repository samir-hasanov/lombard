package www.test.com.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "pledges", indexes = {
    @Index(name = "idx_pledges_credit_id", columnList = "credit_id"),
    @Index(name = "idx_pledges_deleted", columnList = "is_deleted"),
    @Index(name = "idx_pledges_value", columnList = "value"),
    @Index(name = "idx_pledges_purity", columnList = "purity")
})
public class Pledge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(length = 1000)
    private String description; // Girov predmetinin təsviri
    
    @Column(precision = 10, scale = 2)
    private BigDecimal value; // Girov predmetinin qiyməti
    
    private String purity; // Əyarı
    
    @Column(precision = 10, scale = 3)
    private BigDecimal totalWeight; // Ümumi çəkisi
    
    @Column(precision = 10, scale = 3)
    private BigDecimal inputWeight; // Giriş çəkisi
    
    @Column(precision = 10, scale = 3)
    private BigDecimal netWeight; // Xalis çəkisi
    
    @JsonIgnoreProperties("pledge")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "credit_id")
    private Credit credit;
    
    @ElementCollection
    @CollectionTable(name = "pledge_items", joinColumns = @JoinColumn(name = "pledge_id"))
    private List<PledgeItem> pledgeItems = new ArrayList<>(); // Girova dair predmetlər siyahısı

    @Column(name = "is_deleted")
    private boolean deleted;
}