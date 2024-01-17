package ch.postfinance.ccyp.testbackend.service.dto;

import lombok.Data;

@Data
public class PopularCountriesDataDTO {

    private Long id;
    private String name;
    private String chartData;
    private Integer totalTourists;
    private String touristsByCountry;

}
