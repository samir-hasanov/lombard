package www.test.com.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.test.com.dto.request.CustomerRequest;
import www.test.com.dto.response.CustomerDTO;
import www.test.com.entity.Customer;
import www.test.com.exception.ResourceNotFoundException;
import www.test.com.repository.CustomerRepository;
import www.test.com.mapper.CustomerMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Cacheable(value = "customers", key = "#pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<CustomerDTO> getAllCustomers(Pageable pageable) {
        Page<Customer> customers = customerRepository.findByDeletedFalse(pageable);
        return customers.map(customerMapper::toDto);
    }

    @Cacheable(value = "customers", key = "'all'")
    public List<CustomerDTO> getAllCustomers() {
        List<Customer> customers = customerRepository.findByDeletedFalse();
        return customers.stream().map(customerMapper::toDto).collect(Collectors.toList());
    }

    @Cacheable(value = "customers", key = "#id")
    public CustomerDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return customerMapper.toDto(customer);
    }

    @Cacheable(value = "customers", key = "'idNumber_' + #idNumber")
    public CustomerDTO getCustomerByIdNumber(String idNumber) {
        Customer customer = customerRepository.findByIdNumber(idNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID number: " + idNumber));
        return customerMapper.toDto(customer);
    }

    @Cacheable(value = "customers", key = "'branch_' + #branchName")
    public List<CustomerDTO> getCustomersByBranch(String branchName) {
        List<Customer> customers = customerRepository.findByBranchNameAndDeletedFalse(branchName);
        return customers.stream().map(customerMapper::toDto).collect(Collectors.toList());
    }

    @Cacheable(value = "customers", key = "'dateRange_' + #startDate + '_' + #endDate")
    public List<CustomerDTO> getCustomersByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Customer> customers = customerRepository.findByApplicationDateBetween(startDate, endDate);
        return customers.stream().map(customerMapper::toDto).collect(Collectors.toList());
    }

    @Cacheable(value = "customers", key = "'search_' + #searchTerm")
    public List<CustomerDTO> searchCustomersByName(String searchTerm) {
        List<Customer> customers = customerRepository.searchByName(searchTerm);
        return customers.stream().map(customerMapper::toDto).collect(Collectors.toList());
    }

    @Cacheable(value = "customers", key = "'phone_' + #phoneNumber")
    public List<CustomerDTO> getCustomersByPhoneNumber(String phoneNumber) {
        List<Customer> customers = customerRepository.findByPhoneNumber(phoneNumber);
        return customers.stream().map(customerMapper::toDto).collect(Collectors.toList());
    }

    @CacheEvict(value = "customers", allEntries = true)
    public CustomerDTO createCustomer(CustomerRequest customerReq) {
        Customer customer = customerMapper.toEntity(customerReq);
        customer.setApplicationDate(LocalDate.now());
        customer.setDeleted(false);
        
        Customer savedCustomer = customerRepository.save(customer);
        return customerMapper.toDto(savedCustomer);
    }

    @CacheEvict(value = "customers", allEntries = true)
    public CustomerDTO updateCustomer(Long id, CustomerRequest customerReq) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        
        customerMapper.updateEntity(customerReq, customer);
        Customer updatedCustomer = customerRepository.save(customer);
        return customerMapper.toDto(updatedCustomer);
    }

    @CacheEvict(value = "customers", allEntries = true)
    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        customer.setDeleted(true);
        customerRepository.save(customer);
    }

    // Statistics methods
    @Cacheable(value = "statistics", key = "'customerCountByBranch'")
    public Map<String, Long> getCustomerCountByBranch() {
        List<Object[]> results = customerRepository.getCustomerCountByBranch();
        return results.stream()
                .collect(Collectors.toMap(
                    row -> (String) row[0],
                    row -> (Long) row[1]
                ));
    }

    @Cacheable(value = "statistics", key = "'totalCustomers'")
    public long getTotalCustomerCount() {
        return customerRepository.countByDeletedFalse();
    }

    @Cacheable(value = "statistics", key = "'customersByBranch_' + #branchName")
    public long getCustomerCountByBranch(String branchName) {
        return customerRepository.countByBranchNameAndDeletedFalse(branchName);
    }
}