package www.test.com.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import www.test.com.dto.request.CreditRequest;
import www.test.com.dto.response.CreditDTO;
import www.test.com.service.CreditService;

import java.util.List;

@RestController
@RequestMapping("/api/credits")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class CreditController {
    private final CreditService creditService;

    @GetMapping
    public Page<CreditDTO> getAllCredits(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "4") int size) {
        PageRequest pageable = PageRequest.of(page, size);
        return creditService.getAllCredits(pageable);
    }

    @GetMapping("/list")
    public List<CreditDTO> getAllCredits() {

        return creditService.getAllCredits();
    }

    @GetMapping("/{id}")
    public CreditDTO getCreditById(@PathVariable Long id) {
        return creditService.getCreditById(id);
    }

    @PostMapping
    public CreditDTO createCredit(@RequestBody CreditRequest creditReq) {
        return creditService.createCredit(creditReq);
    }

    @PutMapping("/{id}")
    public CreditDTO updateCredit(@PathVariable Long id, @RequestBody CreditRequest creditReq) {
        return creditService.updateCredit(id, creditReq);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCredit(@PathVariable Long id) {
        creditService.deleteCredit(id);
        return ResponseEntity.ok().build();
    }
} 