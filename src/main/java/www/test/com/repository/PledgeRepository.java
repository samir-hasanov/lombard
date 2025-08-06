package www.test.com.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import www.test.com.entity.Pledge;

import java.math.BigDecimal;
import java.util.List;

public interface PledgeRepository extends JpaRepository<Pledge, Long> {
    
    // Basic queries
    List<Pledge> findByDeletedFalse();
    
    // Find by purity
    List<Pledge> findByPurityAndDeletedFalse(String purity);
    
    // Find by credit
    List<Pledge> findByCreditIdAndDeletedFalse(Long creditId);
    
    // Statistics queries
    @Query("SELECT SUM(p.value) FROM Pledge p WHERE p.deleted = false")
    BigDecimal getTotalPledgeValue();
    
    @Query("SELECT AVG(p.value) FROM Pledge p WHERE p.deleted = false")
    BigDecimal getAveragePledgeValue();
    
    @Query("SELECT p.purity, COUNT(p) FROM Pledge p WHERE p.deleted = false GROUP BY p.purity")
    List<Object[]> getPledgesByPurity();
    
    // Find high value pledges
    @Query("SELECT p FROM Pledge p WHERE p.value > :threshold AND p.deleted = false ORDER BY p.value DESC")
    List<Pledge> findHighValuePledges(@Param("threshold") BigDecimal threshold);
    
    // Find by value range
    @Query("SELECT p FROM Pledge p WHERE p.value BETWEEN :minValue AND :maxValue AND p.deleted = false")
    List<Pledge> findByValueBetween(@Param("minValue") BigDecimal minValue, 
                                   @Param("maxValue") BigDecimal maxValue);
    
    // Count by purity
    @Query("SELECT COUNT(p) FROM Pledge p WHERE p.purity = :purity AND p.deleted = false")
    long countByPurity(@Param("purity") String purity);
    
    // Count by credit
    @Query("SELECT COUNT(p) FROM Pledge p WHERE p.credit.id = :creditId AND p.deleted = false")
    long countByCreditId(@Param("creditId") Long creditId);
} 