package ch.postfinance.ccyp.testbackend.service.dto;

import lombok.Data;

import java.util.List;

@Data
public class CountryDTO {
    private Long id;
    private String name;
    private String capital;
    private String currency;
    private long population;
    private String countryCode;
    private String flag;
    private Integer tourists;
    private String tourismTrend;
    private Integer daysUntil100Tourists;

    private List<CityDTO> cities;

}
