package www.test.com.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import www.test.com.dto.request.CreditContractsRequest;
import www.test.com.dto.response.ContractUrlsResponse;
import www.test.com.exception.DocumentGenerationException;
import www.test.com.service.CreditContractsService;

@RestController
@RequestMapping("/api/credits/contracts")
public class CreditContracts {
    @Autowired
    private CreditContractsService creditContractsService;


    @PostMapping
    public ResponseEntity<String> generateCreditContract(@RequestBody CreditContractsRequest request) {
        try {
            String fileUrl = creditContractsService.generateAndUploadCreditContract(request);
            return ResponseEntity.ok(fileUrl);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Sözleşme oluşturulurken hata: " + e.getMessage());
        }
    }


}
