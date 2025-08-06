package www.test.com.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import www.test.com.entity.Customer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    // Basic queries
    List<Customer> findByDeletedFalse();
    
    // Pagination with deleted filter
    Page<Customer> findByDeletedFalse(Pageable pageable);
    
    // Find by ID number
    Optional<Customer> findByIdNumber(String idNumber);
    
    // Find by branch
    List<Customer> findByBranchNameAndDeletedFalse(String branchName);
    
    // Find by application date range
    @Query("SELECT c FROM Customer c WHERE c.applicationDate BETWEEN :startDate AND :endDate AND c.deleted = false")
    List<Customer> findByApplicationDateBetween(@Param("startDate") LocalDate startDate, 
                                              @Param("endDate") LocalDate endDate);
    
    // Count by branch
    @Query("SELECT COUNT(c) FROM Customer c WHERE c.branchName = :branchName AND c.deleted = false")
    long countByBranchName(@Param("branchName") String branchName);
    
    // Search by name (partial match)
    @Query("SELECT c FROM Customer c WHERE " +
           "(LOWER(c.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.fatherName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "c.deleted = false")
    List<Customer> searchByName(@Param("searchTerm") String searchTerm);
    
    // Find customers with phone number
    @Query("SELECT c FROM Customer c WHERE :phoneNumber MEMBER OF c.phoneNumbers AND c.deleted = false")
    List<Customer> findByPhoneNumber(@Param("phoneNumber") String phoneNumber);
    
    // Statistics query
    @Query("SELECT c.branchName, COUNT(c) FROM Customer c WHERE c.deleted = false GROUP BY c.branchName")
    List<Object[]> getCustomerCountByBranch();
    
    // Count methods
    @Query("SELECT COUNT(c) FROM Customer c WHERE c.deleted = false")
    long countByDeletedFalse();
    
    @Query("SELECT COUNT(c) FROM Customer c WHERE c.branchName = :branchName AND c.deleted = false")
    long countByBranchNameAndDeletedFalse(@Param("branchName") String branchName);
} 