package ch.postfinance.ccyp.testbackend.service.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TourismTrendDTO {
    private Long id;
    private Long countryId;
    private String countryTourismTrend;
    private String daysUntil100;

}
