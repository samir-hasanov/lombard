package www.test.com.service;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import www.test.com.dto.request.CreditRequest;
import www.test.com.dto.response.CreditDTO;
import www.test.com.entity.Credit;
import www.test.com.entity.Customer;
import www.test.com.exception.ResourceNotFoundException;
import www.test.com.repository.CreditRepository;
import www.test.com.repository.CustomerRepository;
import www.test.com.mapper.CreditMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class CreditService {
    @Autowired
    private CreditRepository creditRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private CreditMapper creditMapper;

    @Cacheable(value = "credits", key = "#pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<CreditDTO> getAllCredits(Pageable pageable) {
        Page<Credit> credits = creditRepository.findByDeletedFalse(pageable);
        return credits.map(creditMapper::toDto);
    }

    @Cacheable(value = "credits", key = "'all'")
    public List<CreditDTO> getAllCredits() {
        List<Credit> credits = creditRepository.findByDeletedFalse();
        return credits.stream().map(creditMapper::toDto).collect(Collectors.toList());
    }

    @Cacheable(value = "credits", key = "#id")
    public CreditDTO getCreditById(Long id) {
        Credit credit = creditRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Credit not found with id: " + id));
        return creditMapper.toDto(credit);
    }

    @Cacheable(value = "credits", key = "'customer_' + #customerId")
    public List<CreditDTO> getCreditsByCustomer(Long customerId) {
        List<Credit> credits = creditRepository.findByCustomerIdAndDeletedFalse(customerId);
        return credits.stream().map(creditMapper::toDto).collect(Collectors.toList());
    }

    @Cacheable(value = "credits", key = "'dateRange_' + #startDate + '_' + #endDate")
    public List<CreditDTO> getCreditsByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Credit> credits = creditRepository.findByApplicationDateBetween(startDate, endDate);
        return credits.stream().map(creditMapper::toDto).collect(Collectors.toList());
    }

    @Cacheable(value = "credits", key = "'year_' + #year")
    public List<CreditDTO> getCreditsByYear(String year) {
        List<Credit> credits = creditRepository.findByYearAndDeletedFalse(year);
        return credits.stream().map(creditMapper::toDto).collect(Collectors.toList());
    }

    @Transactional
    public CreditDTO createCredit(CreditRequest creditReq) {
        try {
            Optional<Customer> customer = customerRepository.findById(creditReq.getCustomerId());
            log.info("Found customer: {}", customer);

            if (customer.isPresent()) {
                Credit credit = new Credit();

                // Temel alanları ayarla
                credit.setApplicationDate(creditReq.getApplicationDate());
                credit.setAmount(creditReq.getAmount());
                credit.setAmountInWords(creditReq.getAmountInWords());
                credit.setInterestRate(creditReq.getInterestRate());
                credit.setDurationInMonths(creditReq.getDurationInMonths());
                credit.setDurationInWords(creditReq.getDurationInWords());
                credit.setPledgeNumber(creditReq.getPledgeNumber());
                credit.setPledgeAmount(creditReq.getPledgeAmount());
                credit.setYear(creditReq.getYear());
                credit.setDeleted(false);

                // Müşteri ilişkisini ayarla
                credit.setCustomer(customer.get());

                log.info("Creating credit: {}", credit);
                Credit savedCredit = creditRepository.save(credit);
                return creditMapper.toDto(savedCredit);
            } else {
                throw new RuntimeException("Customer not found with id: " + creditReq.getCustomerId());
            }
        } catch (Exception e) {
            log.error("Error creating credit: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create credit: " + e.getMessage(), e);
        }
    }

    public CreditDTO updateCredit(Long id, CreditRequest creditReq) {
        Credit credit = creditRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Credit not found with id: " + id));
        
        credit.setApplicationDate(creditReq.getApplicationDate());
        credit.setAmount(creditReq.getAmount());
        credit.setAmountInWords(creditReq.getAmountInWords());
        credit.setInterestRate(creditReq.getInterestRate());
        credit.setDurationInMonths(creditReq.getDurationInMonths());
        credit.setDurationInWords(creditReq.getDurationInWords());
        credit.setPledgeNumber(creditReq.getPledgeNumber());
        credit.setPledgeAmount(creditReq.getPledgeAmount());
        credit.setYear(creditReq.getYear());

        Credit savedCredit = creditRepository.save(credit);
        return creditMapper.toDto(savedCredit);
    }

    public void deleteCredit(Long id) {
        Credit credit = creditRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Credit not found with id: " + id));
        credit.setDeleted(true);
        creditRepository.save(credit);
    }

    // Statistics methods
    @Cacheable(value = "statistics", key = "'totalCreditAmount'")
    public BigDecimal getTotalCreditAmount() {
        return creditRepository.getTotalCreditAmount();
    }

    @Cacheable(value = "statistics", key = "'avgCreditAmount'")
    public BigDecimal getAverageCreditAmount() {
        List<Credit> credits = creditRepository.findByDeletedFalse();
        if (credits.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal totalAmount = credits.stream()
                .map(Credit::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return totalAmount.divide(BigDecimal.valueOf(credits.size()), 2, BigDecimal.ROUND_HALF_UP);
    }

    @Cacheable(value = "statistics", key = "'totalCreditAmountByYear_' + #year")
    public BigDecimal getTotalCreditAmountByYear(String year) {
        return creditRepository.getTotalCreditAmountByYear(year);
    }

    @Cacheable(value = "statistics", key = "'creditStatisticsByYear'")
    public List<Object[]> getCreditStatisticsByYear() {
        return creditRepository.getCreditStatisticsByYear();
    }

    @Cacheable(value = "statistics", key = "'creditStatisticsByBranch'")
    public List<Object[]> getCreditStatisticsByBranch() {
        return creditRepository.getCreditStatisticsByBranch();
    }

    @Cacheable(value = "statistics", key = "'highValueCredits_' + #threshold")
    public List<CreditDTO> getHighValueCredits(BigDecimal threshold) {
        List<Credit> credits = creditRepository.findHighValueCredits(threshold);
        return credits.stream().map(creditMapper::toDto).collect(Collectors.toList());
    }

    @Cacheable(value = "statistics", key = "'creditCountByCustomer_' + #customerId")
    public long getCreditCountByCustomer(Long customerId) {
        return creditRepository.countByCustomerId(customerId);
    }
} 