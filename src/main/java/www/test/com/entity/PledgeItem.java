package www.test.com.entity;

import jakarta.persistence.Embeddable;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Embeddable
public class PledgeItem {
    private String description; // Predmetin təsviri
    private String purity; // Əyarı
    private BigDecimal totalWeight; // Ümumi çəkisi
    private BigDecimal inputWeight; // Giriş çəkisi
    private BigDecimal netWeight; // Xalis çəkisi
} 