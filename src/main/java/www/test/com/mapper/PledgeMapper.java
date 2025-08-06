package www.test.com.mapper;

import org.springframework.stereotype.Component;
import www.test.com.dto.response.PledgeDTO;
import www.test.com.entity.Pledge;

@Component
public class PledgeMapper {

    public PledgeDTO toDto(Pledge pledge) {
        if (pledge == null) {
            return null;
        }

        return PledgeDTO.builder()
                .id(pledge.getId())
                .description(pledge.getDescription())
                .value(pledge.getValue())
                .purity(pledge.getPurity())
                .totalWeight(pledge.getTotalWeight())
                .inputWeight(pledge.getInputWeight())
                .netWeight(pledge.getNetWeight())
                .build();
    }
} 