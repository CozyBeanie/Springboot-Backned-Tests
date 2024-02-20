package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.MultiSeries;
import ch.postfinance.ccyp.testbackend.domain.SingleSeries;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;


@Service
public class TourismTrendService {
    private final PredictionService predictionService;
    private final CountryService countryService;
    private final JsonProcessingService jsonProcessingService;
    private final ObjectMapper objectMapper;

    public TourismTrendService(PredictionService predictionService, CountryService countryService, JsonProcessingService jsonProcessingService, ObjectMapper objectMapper) {
        this.predictionService = predictionService;
        this.countryService = countryService;
        this.jsonProcessingService = jsonProcessingService;
        this.objectMapper = objectMapper;
    }

    @Scheduled(cron = "0 27 11 * * 1-5")
    public void updateCountryTourismTrends() {
        List<Country> allCountries = countryService.getAllCountries();
        for (Country country : allCountries) {
            updateTourismTrend(country);
            countryService.saveCountry(country);
        }
    }

    @Scheduled(cron = "0 14 11 * * *")
    public void clearCountryTourismHistory() throws JsonProcessingException {
        List<Country> allCountries = countryService.getAllCountries();
        for (Country country : allCountries) {
            MultiSeries[] tourismTrend = jsonProcessingService.deserializeMultiSeries(country.getTourismTrend());
            tourismTrend[0].getSeries().clear();
            String updatedTourismTrend = objectMapper.writeValueAsString(tourismTrend);
            country.setTourismTrend(updatedTourismTrend);
            countryService.saveCountry(country);
        }
    }

    public void updateTourismTrend(Country country) {
        MultiSeries[] tourismTrend = jsonProcessingService.deserializeMultiSeries(country.getTourismTrend());
        List<SingleSeries> tourismHistory = tourismTrend[0].getSeries();
        SingleSeries entry = new SingleSeries(LocalDate.now().toString(), country.getTourists());
        tourismHistory.add(entry);
        country.setTourismTrend(jsonProcessingService.serialize(tourismTrend));

        if (country.getTourists() != 0) {
            predictionService.updateTourismPrediction(country);
        }
    }
}
