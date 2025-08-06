package www.test.com.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import www.test.com.entity.Credit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface CreditRepository extends JpaRepository<Credit, Long> {
    
    // Basic queries
    Page<Credit> findByDeletedFalse(Pageable pageable);
    List<Credit> findByDeletedFalse();
    
    // Find by customer
    List<Credit> findByCustomerIdAndDeletedFalse(Long customerId);
    
    // Find by pledge number
    Credit findByPledgeNumber(String pledgeNumber);
    
    // Find by year
    List<Credit> findByYearAndDeletedFalse(String year);
    
    // Find by application date range
    @Query("SELECT c FROM Credit c WHERE c.applicationDate BETWEEN :startDate AND :endDate AND c.deleted = false")
    List<Credit> findByApplicationDateBetween(@Param("startDate") LocalDate startDate, 
                                            @Param("endDate") LocalDate endDate);
    
    // Find by amount range
    @Query("SELECT c FROM Credit c WHERE c.amount BETWEEN :minAmount AND :maxAmount AND c.deleted = false")
    List<Credit> findByAmountBetween(@Param("minAmount") BigDecimal minAmount, 
                                   @Param("maxAmount") BigDecimal maxAmount);
    
    // Find by interest rate range
    @Query("SELECT c FROM Credit c WHERE c.interestRate BETWEEN :minRate AND :maxRate AND c.deleted = false")
    List<Credit> findByInterestRateBetween(@Param("minRate") BigDecimal minRate, 
                                         @Param("maxRate") BigDecimal maxRate);
    
    // Statistics queries
    @Query("SELECT SUM(c.amount) FROM Credit c WHERE c.deleted = false")
    BigDecimal getTotalCreditAmount();
    
    @Query("SELECT SUM(c.amount) FROM Credit c WHERE c.year = :year AND c.deleted = false")
    BigDecimal getTotalCreditAmountByYear(@Param("year") String year);
    
    @Query("SELECT c.year, SUM(c.amount), COUNT(c) FROM Credit c WHERE c.deleted = false GROUP BY c.year")
    List<Object[]> getCreditStatisticsByYear();
    
    @Query("SELECT c.customer.branchName, SUM(c.amount), COUNT(c) FROM Credit c WHERE c.deleted = false GROUP BY c.customer.branchName")
    List<Object[]> getCreditStatisticsByBranch();
    
    // Search by pledge number (partial match)
    @Query("SELECT c FROM Credit c WHERE c.pledgeNumber LIKE CONCAT('%', :searchTerm, '%') AND c.deleted = false")
    List<Credit> searchByPledgeNumber(@Param("searchTerm") String searchTerm);
    
    // Find credits with high amounts (for monitoring)
    @Query("SELECT c FROM Credit c WHERE c.amount > :threshold AND c.deleted = false ORDER BY c.amount DESC")
    List<Credit> findHighValueCredits(@Param("threshold") BigDecimal threshold);
    
    // Count by customer
    @Query("SELECT COUNT(c) FROM Credit c WHERE c.customer.id = :customerId AND c.deleted = false")
    long countByCustomerId(@Param("customerId") Long customerId);
} 