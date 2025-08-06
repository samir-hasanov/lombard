package www.test.com.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.test.com.repository.CreditRepository;
import www.test.com.repository.CustomerRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PerformanceMonitoringService {

    private final JdbcTemplate jdbcTemplate;
    private final CreditRepository creditRepository;
    private final CustomerRepository customerRepository;

    /**
     * Database performance metrics
     */
    @Cacheable(value = "performance", key = "'db_metrics'")
    public Map<String, Object> getDatabaseMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        try {
            // Table sizes
            metrics.put("userCount", getUserCount());
            metrics.put("customerCount", getCustomerCount());
            metrics.put("creditCount", getCreditCount());
            metrics.put("pledgeCount", getPledgeCount());
            
            // Performance metrics
            metrics.put("avgCreditAmount", getAverageCreditAmount());
            metrics.put("totalCreditAmount", getTotalCreditAmount());
            metrics.put("avgPledgeValue", getAveragePledgeValue());
            metrics.put("totalPledgeValue", getTotalPledgeValue());
            
            // Recent activity
            metrics.put("recentCustomers", getRecentCustomerCount());
            metrics.put("recentCredits", getRecentCreditCount());
            
            // Cache hit rates (if using Redis)
            metrics.put("cacheHitRate", getCacheHitRate());
            
        } catch (Exception e) {
            log.error("Error getting database metrics", e);
            metrics.put("error", e.getMessage());
        }
        
        return metrics;
    }

    /**
     * Query performance analysis
     */
    public Map<String, Long> getQueryPerformanceStats() {
        Map<String, Long> stats = new HashMap<>();
        
        try {
            // Slow query detection
            stats.put("slowQueries", getSlowQueryCount());
            stats.put("totalQueries", getTotalQueryCount());
            stats.put("avgQueryTime", getAverageQueryTime());
            
        } catch (Exception e) {
            log.error("Error getting query performance stats", e);
        }
        
        return stats;
    }

    /**
     * Index usage statistics
     */
    public List<Map<String, Object>> getIndexUsageStats() {
        String sql = """
            SELECT 
                schemaname,
                tablename,
                indexname,
                idx_scan,
                idx_tup_read,
                idx_tup_fetch
            FROM pg_stat_user_indexes 
            WHERE schemaname = 'public'
            ORDER BY idx_scan DESC
            LIMIT 20
            """;
        
        return jdbcTemplate.queryForList(sql);
    }

    /**
     * Table statistics
     */
    public List<Map<String, Object>> getTableStats() {
        String sql = """
            SELECT 
                schemaname,
                tablename,
                n_tup_ins,
                n_tup_upd,
                n_tup_del,
                n_live_tup,
                n_dead_tup,
                last_vacuum,
                last_autovacuum,
                last_analyze,
                last_autoanalyze
            FROM pg_stat_user_tables 
            WHERE schemaname = 'public'
            ORDER BY n_live_tup DESC
            """;
        
        return jdbcTemplate.queryForList(sql);
    }

    /**
     * Connection pool statistics
     */
    public Map<String, Object> getConnectionPoolStats() {
        String sql = """
            SELECT 
                datname,
                numbackends,
                xact_commit,
                xact_rollback,
                blks_read,
                blks_hit,
                tup_returned,
                tup_fetched,
                tup_inserted,
                tup_updated,
                tup_deleted
            FROM pg_stat_database 
            WHERE datname = 'lombard'
            """;
        
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);
        return results.isEmpty() ? new HashMap<>() : results.get(0);
    }

    // Helper methods
    private Long getUserCount() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM lombard_users WHERE active = true", Long.class);
    }

    private Long getCustomerCount() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM customers WHERE is_deleted = false", Long.class);
    }

    private Long getCreditCount() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM credits WHERE is_deleted = false", Long.class);
    }

    private Long getPledgeCount() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pledges WHERE is_deleted = false", Long.class);
    }

    private BigDecimal getAverageCreditAmount() {
        return jdbcTemplate.queryForObject(
            "SELECT AVG(amount) FROM credits WHERE is_deleted = false", 
            BigDecimal.class
        );
    }

    private BigDecimal getTotalCreditAmount() {
        return jdbcTemplate.queryForObject(
            "SELECT SUM(amount) FROM credits WHERE is_deleted = false", 
            BigDecimal.class
        );
    }

    private BigDecimal getAveragePledgeValue() {
        return jdbcTemplate.queryForObject(
            "SELECT AVG(value) FROM pledges WHERE is_deleted = false", 
            BigDecimal.class
        );
    }

    private BigDecimal getTotalPledgeValue() {
        return jdbcTemplate.queryForObject(
            "SELECT SUM(value) FROM pledges WHERE is_deleted = false", 
            BigDecimal.class
        );
    }

    private Long getRecentCustomerCount() {
        LocalDate weekAgo = LocalDate.now().minusWeeks(1);
        return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM customers WHERE application_date >= ? AND is_deleted = false",
            Long.class, weekAgo
        );
    }

    private Long getRecentCreditCount() {
        LocalDate weekAgo = LocalDate.now().minusWeeks(1);
        return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM credits WHERE application_date >= ? AND is_deleted = false",
            Long.class, weekAgo
        );
    }

    private Double getCacheHitRate() {
        // This would need to be implemented based on your cache implementation
        return 0.85; // Placeholder
    }

    private Long getSlowQueryCount() {
        // This would need to be implemented based on your logging setup
        return 0L; // Placeholder
    }

    private Long getTotalQueryCount() {
        // This would need to be implemented based on your logging setup
        return 0L; // Placeholder
    }

    private Long getAverageQueryTime() {
        // This would need to be implemented based on your logging setup
        return 0L; // Placeholder
    }

    /**
     * Update table statistics
     */
    public void updateTableStatistics() {
        try {
            jdbcTemplate.execute("SELECT update_table_statistics()");
            log.info("Table statistics updated successfully");
        } catch (Exception e) {
            log.error("Error updating table statistics", e);
        }
    }

    /**
     * Vacuum and analyze tables
     */
    public void vacuumAndAnalyzeTables() {
        try {
            String[] tables = {"lombard_users", "customers", "credits", "pledges", "tokens"};
            for (String table : tables) {
                jdbcTemplate.execute("VACUUM ANALYZE " + table);
            }
            log.info("Vacuum and analyze completed successfully");
        } catch (Exception e) {
            log.error("Error during vacuum and analyze", e);
        }
    }
} 