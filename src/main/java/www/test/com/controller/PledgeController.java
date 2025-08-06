package www.test.com.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import www.test.com.dto.response.PledgeDTO;
import www.test.com.entity.Pledge;
import www.test.com.service.PledgeService;

import java.util.List;

@RestController
@RequestMapping("/api/pledges")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class PledgeController {
    private final PledgeService pledgeService;

    @GetMapping
    public List<PledgeDTO> getAllPledges() {
        return pledgeService.getAllPledges();
    }

    @GetMapping("/{id}")
    public PledgeDTO getPledgeById(@PathVariable Long id) {
        return pledgeService.getPledgeById(id);
    }

    @PostMapping
    public Pledge createPledge(@RequestBody Pledge pledge) {
        return pledgeService.createPledge(pledge);
    }

    @PutMapping("/{id}")
    public Pledge updatePledge(@PathVariable Long id, @RequestBody Pledge pledgeDetails) {
        return pledgeService.updatePledge(id, pledgeDetails);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePledge(@PathVariable Long id) {
        pledgeService.deletePledge(id);
        return ResponseEntity.ok().build();
    }
} 