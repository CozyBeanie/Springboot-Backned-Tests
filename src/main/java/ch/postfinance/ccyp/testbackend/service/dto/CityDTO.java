package ch.postfinance.ccyp.testbackend.service.dto;

import lombok.Data;

@Data
public class CityDTO {
    private Long geonameId;
    private String name;
    private String countryCode;
    private String latitude;
    private String longitude;
}
