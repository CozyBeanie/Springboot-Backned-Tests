package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.exception.JsonHandlingException;
import ch.postfinance.ccyp.testbackend.mapper.CountryMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;


@Service
@Slf4j
public class TourismTrendService {

    private final ObjectMapper objectMapper;
    private final CountryMapper countryMapper;
    private final PredictionService predictionService;
    private final CountryService countryService;

    public TourismTrendService(ObjectMapper objectMapper, CountryMapper countryMapper, PredictionService predictionService, CountryService countryService) {

        this.objectMapper = objectMapper;
        this.countryMapper = countryMapper;
        this.predictionService = predictionService;
        this.countryService = countryService;
    }

    @Scheduled(cron = "0 28 13 * * 1-5")
    public void updateCountryTourismTrends() {
        List<Country> allCountries = countryService.findAll().stream().map(countryMapper::toEntity).toList();
        for (Country country : allCountries) {
            updateTourismTrend(country);
            countryService.updateCountryTourismTrend(country);
        }
    }

    @Scheduled(cron = "0 32 08 * * *")
    public void clearCountryTourismHistory() {
        List<Country> allCountries = countryService.findAll().stream().map(countryMapper::toEntity).toList();
        for (Country country : allCountries) {
            clearTourismHistory(country);
            countryService.updateCountryTourismTrend(country);
        }
    }

    public void updateTourismTrend(Country country) {
        try {
            JsonNode tourismTrend = objectMapper.readTree(country.getTourismTrend());
            ArrayNode tourismHistory = (ArrayNode) (tourismTrend.get(0)).get("series");
            ObjectNode tourismHistoryEntry = objectMapper.createObjectNode();
            tourismHistoryEntry.put("value", country.getTourists());
            tourismHistoryEntry.put("name", String.valueOf(LocalDate.now()));
            tourismHistory.add(tourismHistoryEntry);
            country.setTourismTrend(objectMapper.writeValueAsString(tourismTrend));
        } catch (JsonProcessingException je) {
            log.error("Error handling JSON", je);
            throw new JsonHandlingException(je);
        }
        if (country.getTourists() != 0) {
            predictionService.updateTourismPrediction(country);
        }

    }

    private JsonNode getTourismTrend(Country country) {
        try {
            return objectMapper.readTree(country.getTourismTrend());
        } catch (JsonProcessingException je) {
            log.error("Error reading JSON", je);
            throw new JsonHandlingException(je);
        }
    }

    private String serialize(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException je) {
            log.error("Error writing JSON", je);
            throw new JsonHandlingException(je);
        }
    }

    public void clearTourismHistory(Country country) {
        JsonNode tourismTrend = getTourismTrend(country);
        for (JsonNode tourismTrendEntry : tourismTrend) {
            if (tourismTrendEntry.get("name").asText().equals("Tourismusverlauf")) {
                ((ObjectNode) tourismTrendEntry).putArray("series").removeAll();
                break;
            }
        }
        country.setTourismTrend(serialize(tourismTrend));
    }
}
