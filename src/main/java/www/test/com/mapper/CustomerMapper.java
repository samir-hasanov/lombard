package www.test.com.mapper;

import org.springframework.stereotype.Component;
import www.test.com.dto.request.CustomerRequest;
import www.test.com.dto.response.CustomerDTO;
import www.test.com.entity.Customer;

import java.time.format.DateTimeFormatter;

@Component
public class CustomerMapper {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public CustomerDTO toDto(Customer customer) {
        if (customer == null) {
            return null;
        }

        return CustomerDTO.builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .fatherName(customer.getFatherName())
                .idNumber(customer.getIdNumber())
                .idIssueDate(customer.getIdIssueDate())
                .idIssuingAuthority(customer.getIdIssuingAuthority())
                .registeredAddress(customer.getRegisteredAddress())
                .actualAddress(customer.getActualAddress())
                .phoneNumbers(customer.getPhoneNumbers())
                .actualExchangeRate(customer.getActualExchangeRate())
                .branchName(customer.getBranchName())
                .applicationDate(customer.getApplicationDate())
                .build();
    }

    public Customer toEntity(CustomerRequest customerReq) {
        if (customerReq == null) {
            return null;
        }

        Customer customer = new Customer();
        customer.setFirstName(customerReq.getFirstName());
        customer.setLastName(customerReq.getLastName());
        customer.setFatherName(customerReq.getFatherName());
        customer.setIdNumber(customerReq.getIdNumber());
        customer.setIdIssueDate(customerReq.getIdIssueDate());
        customer.setIdIssuingAuthority(customerReq.getIdIssuingAuthority());
        customer.setRegisteredAddress(customerReq.getRegisteredAddress());
        customer.setActualAddress(customerReq.getActualAddress());
        customer.setPhoneNumbers(customerReq.getPhoneNumbers());
        customer.setActualExchangeRate(customerReq.getActualExchangeRate());
        customer.setBranchName(customerReq.getBranchName());
        customer.setApplicationDate(customerReq.getApplicationDate());
        customer.setDeleted(false);

        return customer;
    }

    public void updateEntity(CustomerRequest customerReq, Customer customer) {
        if (customerReq == null || customer == null) {
            return;
        }

        if (customerReq.getFirstName() != null) {
            customer.setFirstName(customerReq.getFirstName());
        }
        if (customerReq.getLastName() != null) {
            customer.setLastName(customerReq.getLastName());
        }
        if (customerReq.getFatherName() != null) {
            customer.setFatherName(customerReq.getFatherName());
        }
        if (customerReq.getIdNumber() != null) {
            customer.setIdNumber(customerReq.getIdNumber());
        }
        if (customerReq.getIdIssueDate() != null) {
            customer.setIdIssueDate(customerReq.getIdIssueDate());
        }
        if (customerReq.getIdIssuingAuthority() != null) {
            customer.setIdIssuingAuthority(customerReq.getIdIssuingAuthority());
        }
        if (customerReq.getRegisteredAddress() != null) {
            customer.setRegisteredAddress(customerReq.getRegisteredAddress());
        }
        if (customerReq.getActualAddress() != null) {
            customer.setActualAddress(customerReq.getActualAddress());
        }
        if (customerReq.getPhoneNumbers() != null) {
            customer.setPhoneNumbers(customerReq.getPhoneNumbers());
        }
        if (customerReq.getActualExchangeRate() != null) {
            customer.setActualExchangeRate(customerReq.getActualExchangeRate());
        }
        if (customerReq.getBranchName() != null) {
            customer.setBranchName(customerReq.getBranchName());
        }
        if (customerReq.getApplicationDate() != null) {
            customer.setApplicationDate(customerReq.getApplicationDate());
        }
    }
} 