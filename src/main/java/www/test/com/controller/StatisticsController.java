package www.test.com.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import www.test.com.service.CustomerService;
import www.test.com.service.CreditService;
import www.test.com.service.PledgeService;
import www.test.com.service.PerformanceMonitoringService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final CustomerService customerService;
    private final CreditService creditService;
    private final PledgeService pledgeService;
    private final PerformanceMonitoringService performanceMonitoringService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('VIEW_STATISTICS')")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // Basic counts
            stats.put("totalCustomers", customerService.getTotalCustomerCount());
            stats.put("totalCredits", creditService.getAllCredits().size());
            stats.put("totalPledges", pledgeService.getAllPledges().size());
            
            // Financial stats
            BigDecimal totalCreditAmount = creditService.getTotalCreditAmount();
            BigDecimal totalPledgeValue = pledgeService.getTotalPledgeValue();
            
            stats.put("totalCreditAmount", totalCreditAmount);
            stats.put("totalPledgeValue", totalPledgeValue);
            
            // Recent activity (last 7 days)
            LocalDate weekAgo = LocalDate.now().minusWeeks(1);
            stats.put("recentCustomers", customerService.getCustomersByDateRange(weekAgo, LocalDate.now()).size());
            stats.put("recentCredits", creditService.getCreditsByDateRange(weekAgo, LocalDate.now()).size());
            
            // Averages
            if (creditService.getAllCredits().size() > 0) {
                stats.put("avgCreditAmount", totalCreditAmount.divide(BigDecimal.valueOf(creditService.getAllCredits().size()), 2, BigDecimal.ROUND_HALF_UP));
            }
            
            if (pledgeService.getAllPledges().size() > 0) {
                stats.put("avgPledgeValue", totalPledgeValue.divide(BigDecimal.valueOf(pledgeService.getAllPledges().size()), 2, BigDecimal.ROUND_HALF_UP));
            }
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            log.error("Error getting dashboard statistics", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/customers")
    @PreAuthorize("hasAuthority('VIEW_STATISTICS')")
    public ResponseEntity<Map<String, Object>> getCustomerStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            stats.put("totalCustomers", customerService.getTotalCustomerCount());
            stats.put("customersByBranch", customerService.getCustomerCountByBranch());
            
            // Recent customers by date
            LocalDate monthAgo = LocalDate.now().minusMonths(1);
            stats.put("customersThisMonth", customerService.getCustomersByDateRange(monthAgo, LocalDate.now()).size());
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            log.error("Error getting customer statistics", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/credits")
    @PreAuthorize("hasAuthority('VIEW_STATISTICS')")
    public ResponseEntity<Map<String, Object>> getCreditStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            stats.put("totalCredits", creditService.getAllCredits().size());
            stats.put("totalCreditAmount", creditService.getTotalCreditAmount());
            stats.put("avgCreditAmount", creditService.getAverageCreditAmount());
            
            // Credits by year
            stats.put("creditsByYear", creditService.getCreditStatisticsByYear());
            
            // Credits by branch
            stats.put("creditsByBranch", creditService.getCreditStatisticsByBranch());
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            log.error("Error getting credit statistics", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/pledges")
    @PreAuthorize("hasAuthority('VIEW_STATISTICS')")
    public ResponseEntity<Map<String, Object>> getPledgeStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            stats.put("totalPledges", pledgeService.getAllPledges().size());
            stats.put("totalPledgeValue", pledgeService.getTotalPledgeValue());
            stats.put("avgPledgeValue", pledgeService.getAveragePledgeValue());
            
            // Pledges by purity
            stats.put("pledgesByPurity", pledgeService.getPledgesByPurity());
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            log.error("Error getting pledge statistics", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/performance/metrics")
    @PreAuthorize("hasAuthority('VIEW_STATISTICS')")
    public ResponseEntity<Map<String, Object>> getPerformanceMetrics() {
        try {
            Map<String, Object> metrics = performanceMonitoringService.getDatabaseMetrics();
            return ResponseEntity.ok(metrics);
            
        } catch (Exception e) {
            log.error("Error getting performance metrics", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/performance/database")
    @PreAuthorize("hasAuthority('VIEW_STATISTICS')")
    public ResponseEntity<Map<String, Object>> getDatabaseStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            stats.put("tableStats", performanceMonitoringService.getTableStats());
            stats.put("connectionPoolStats", performanceMonitoringService.getConnectionPoolStats());
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            log.error("Error getting database statistics", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/performance/indexes")
    @PreAuthorize("hasAuthority('VIEW_STATISTICS')")
    public ResponseEntity<List<Map<String, Object>>> getIndexUsageStats() {
        try {
            List<Map<String, Object>> indexStats = performanceMonitoringService.getIndexUsageStats();
            return ResponseEntity.ok(indexStats);
            
        } catch (Exception e) {
            log.error("Error getting index usage statistics", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/performance/update-stats")
    @PreAuthorize("hasAuthority('VIEW_STATISTICS')")
    public ResponseEntity<Void> updateTableStatistics() {
        try {
            performanceMonitoringService.updateTableStatistics();
            return ResponseEntity.ok().build();
            
        } catch (Exception e) {
            log.error("Error updating table statistics", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/performance/vacuum")
    @PreAuthorize("hasAuthority('VIEW_STATISTICS')")
    public ResponseEntity<Void> vacuumAndAnalyzeTables() {
        try {
            performanceMonitoringService.vacuumAndAnalyzeTables();
            return ResponseEntity.ok().build();
            
        } catch (Exception e) {
            log.error("Error during vacuum and analyze", e);
            return ResponseEntity.internalServerError().build();
        }
    }
} 