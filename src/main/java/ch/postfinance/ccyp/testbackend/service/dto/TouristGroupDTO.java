package ch.postfinance.ccyp.testbackend.service.dto;

import lombok.Data;

@Data
public class TouristGroupDTO {
    private Long id;
    private Long countryId;
    private Integer groupSize;
}
