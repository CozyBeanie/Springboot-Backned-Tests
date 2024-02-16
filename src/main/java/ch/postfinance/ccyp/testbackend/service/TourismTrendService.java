package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.mapper.CountryMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;


@Service
public class TourismTrendService {

    private final CountryMapper countryMapper;
    private final PredictionService predictionService;
    private final CountryService countryService;
    private final JsonProcessingService jsonProcessingService;

    public TourismTrendService(CountryMapper countryMapper, PredictionService predictionService, CountryService countryService, JsonProcessingService jsonProcessingService) {
        this.countryMapper = countryMapper;
        this.predictionService = predictionService;
        this.countryService = countryService;
        this.jsonProcessingService = jsonProcessingService;
    }

    @Scheduled(cron = "0 14 16 * * 1-5")
    public void updateCountryTourismTrends() {
        List<Country> allCountries = countryService.findAll().stream().map(countryMapper::toEntity).toList();
        for (Country country : allCountries) {
            updateTourismTrend(country);
            countryService.saveCountry(country);
        }
    }

    @Scheduled(cron = "0 32 08 1 * *")
    public void clearCountryTourismHistory() {
        List<Country> allCountries = countryService.findAll().stream().map(countryMapper::toEntity).toList();
        for (Country country : allCountries) {
            jsonProcessingService.clearTourismTrendSeries(country, "Tourismusverlauf");
            countryService.saveCountry(country);
        }
    }

    public void updateTourismTrend(Country country) {
        JsonNode tourismTrend = jsonProcessingService.parseJsonTreeFromString(country.getTourismTrend());
        ArrayNode tourismHistory = jsonProcessingService.extractJsonArrayFromTourismTrend(tourismTrend, 0);
        ObjectNode tourismHistoryEntry = jsonProcessingService.createJsonObject();
        jsonProcessingService.addEntryToJsonObject(tourismHistoryEntry, country.getTourists(), LocalDate.now().toString());
        tourismHistory.add(tourismHistoryEntry);
        country.setTourismTrend(jsonProcessingService.serialize(tourismTrend));
        if (country.getTourists() != 0) {
            predictionService.updateTourismPrediction(country);
        }
    }
}
