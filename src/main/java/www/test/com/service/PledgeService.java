package www.test.com.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import www.test.com.dto.response.PledgeDTO;
import www.test.com.entity.Pledge;
import www.test.com.exception.ResourceNotFoundException;
import www.test.com.repository.PledgeRepository;
import www.test.com.mapper.PledgeMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PledgeService {
    private final PledgeRepository pledgeRepository;
    private final PledgeMapper pledgeMapper;

    @Cacheable(value = "pledges", key = "'all'")
    public List<PledgeDTO> getAllPledges() {
        List<Pledge> pledges = pledgeRepository.findByDeletedFalse();
        return pledges.stream()
                .map(pledgeMapper::toDto)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "pledges", key = "#id")
    public PledgeDTO getPledgeById(Long id) {
        Pledge pledge = pledgeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pledge not found with id: " + id));
        return pledgeMapper.toDto(pledge);
    }

    public Pledge getPledgeEntityById(Long id) {
        return pledgeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pledge not found with id: " + id));
    }

    public Pledge createPledge(Pledge pledge) {
        pledge.setDeleted(false);
        return pledgeRepository.save(pledge);
    }

    public Pledge updatePledge(Long id, Pledge pledgeDetails) {
        Pledge pledge = getPledgeEntityById(id);
        
        pledge.setDescription(pledgeDetails.getDescription());
        pledge.setValue(pledgeDetails.getValue());
        pledge.setPurity(pledgeDetails.getPurity());
        pledge.setTotalWeight(pledgeDetails.getTotalWeight());
        pledge.setInputWeight(pledgeDetails.getInputWeight());
        pledge.setNetWeight(pledgeDetails.getNetWeight());
        pledge.setCredit(pledgeDetails.getCredit());
        pledge.setPledgeItems(pledgeDetails.getPledgeItems());

        return pledgeRepository.save(pledge);
    }

    public void deletePledge(Long id) {
        Pledge pledge = getPledgeEntityById(id);
        pledge.setDeleted(true);
        pledgeRepository.save(pledge);
    }

    // Statistics methods
    @Cacheable(value = "statistics", key = "'totalPledgeValue'")
    public BigDecimal getTotalPledgeValue() {
        return pledgeRepository.getTotalPledgeValue();
    }

    @Cacheable(value = "statistics", key = "'avgPledgeValue'")
    public BigDecimal getAveragePledgeValue() {
        return pledgeRepository.getAveragePledgeValue();
    }

    @Cacheable(value = "statistics", key = "'pledgesByPurity'")
    public Map<String, Long> getPledgesByPurity() {
        List<Object[]> results = pledgeRepository.getPledgesByPurity();
        return results.stream()
                .collect(Collectors.toMap(
                    row -> (String) row[0],
                    row -> (Long) row[1]
                ));
    }

    @Cacheable(value = "statistics", key = "'highValuePledges_' + #threshold")
    public List<PledgeDTO> getHighValuePledges(BigDecimal threshold) {
        List<Pledge> pledges = pledgeRepository.findHighValuePledges(threshold);
        return pledges.stream().map(pledgeMapper::toDto).collect(Collectors.toList());
    }

    @Cacheable(value = "statistics", key = "'pledgesByPurity_' + #purity")
    public List<PledgeDTO> getPledgesByPurity(String purity) {
        List<Pledge> pledges = pledgeRepository.findByPurityAndDeletedFalse(purity);
        return pledges.stream().map(pledgeMapper::toDto).collect(Collectors.toList());
    }
} 