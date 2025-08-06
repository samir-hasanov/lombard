package www.test.com.mapper;

import org.springframework.stereotype.Component;
import www.test.com.dto.response.CreditDTO;
import www.test.com.entity.Credit;

@Component
public class CreditMapper {

    public CreditDTO toDto(Credit credit) {
        if (credit == null) {
            return null;
        }

        return CreditDTO.builder()
                .id(credit.getId())
                .applicationDate(credit.getApplicationDate())
                .amount(credit.getAmount())
                .amountInWords(credit.getAmountInWords())
                .interestRate(credit.getInterestRate())
                .durationInMonths(credit.getDurationInMonths())
                .durationInWords(credit.getDurationInWords())
                .pledgeNumber(credit.getPledgeNumber())
                .pledgeAmount(credit.getPledgeAmount())
                .year(credit.getYear())
                .build();
    }
} 