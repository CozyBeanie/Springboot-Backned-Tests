package ch.postfinance.ccyp.testbackend.service.dto;

import lombok.Data;

@Data
public class TourismDTO {
    private Long id;
    private Long countryId;
    private int touristsAmount;

}
