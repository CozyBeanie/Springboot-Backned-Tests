package ch.postfinance.ccyp.testbackend.service.dto;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CountryLogDTO {
    private Long id;
    private CountryDTO country;
    private String user;
    private LocalDateTime time;
    private String changes;
}
