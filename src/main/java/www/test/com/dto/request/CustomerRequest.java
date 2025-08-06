package www.test.com.dto.request;

import java.time.LocalDate;
import java.util.List;

public class CustomerRequest {
    private String firstName;
    private String lastName;
    private String fatherName;
    private String idNumber;
    private LocalDate idIssueDate;
    private String idIssuingAuthority;
    private String registeredAddress;
    private String actualAddress;
    private List<String> phoneNumbers;
    private Double actualExchangeRate;
    private String branchName;
    private LocalDate applicationDate;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public LocalDate getIdIssueDate() { return idIssueDate; }
    public void setIdIssueDate(LocalDate idIssueDate) { this.idIssueDate = idIssueDate; }

    public String getIdIssuingAuthority() { return idIssuingAuthority; }
    public void setIdIssuingAuthority(String idIssuingAuthority) { this.idIssuingAuthority = idIssuingAuthority; }

    public String getRegisteredAddress() { return registeredAddress; }
    public void setRegisteredAddress(String registeredAddress) { this.registeredAddress = registeredAddress; }

    public String getActualAddress() { return actualAddress; }
    public void setActualAddress(String actualAddress) { this.actualAddress = actualAddress; }

    public List<String> getPhoneNumbers() { return phoneNumbers; }
    public void setPhoneNumbers(List<String> phoneNumbers) { this.phoneNumbers = phoneNumbers; }

    public Double getActualExchangeRate() { return actualExchangeRate; }
    public void setActualExchangeRate(Double actualExchangeRate) { this.actualExchangeRate = actualExchangeRate; }

    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }

    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }
}
