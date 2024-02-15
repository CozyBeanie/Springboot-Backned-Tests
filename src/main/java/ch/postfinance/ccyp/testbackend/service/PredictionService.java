package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.Tourism;
import ch.postfinance.ccyp.testbackend.exception.JsonHandlingException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PredictionService {
    private final ObjectMapper objectMapper;
    private final TourismService tourismService;

    public PredictionService(ObjectMapper objectMapper, TourismService tourismService) {
        this.objectMapper = objectMapper;
        this.tourismService = tourismService;
    }

    public void updateTourismPrediction(Country country) {
        clearExistingPrediction(country);
        JsonNode tourismTrend = getTourismTrend(country);
        ArrayNode tourismPrediction = (ArrayNode) tourismTrend.get(1).get("series");
        LocalDate date = LocalDate.now();
        int averageTourists = calculateAverageTourists(country);
        if (averageTourists == 0) {
            return;
        }
        int daysUntilNoMoreTourists = daysUntilNoMoreTourists(country, averageTourists);
        int remainingTourists = country.getTourists();

        for (int days = 1; days <= daysUntilNoMoreTourists; days++) {
            int predictedTourists = calculatePredictedTourists(averageTourists, tourismPrediction, country);
            addTourismPredictionEntry(tourismPrediction, date, predictedTourists);
            date = date.plusDays(1);
        }


        addTourismPredictionEntry(tourismPrediction, date, 0);
        country.setTourismTrend(serialize(tourismTrend));
        country.setDaysUntil100Tourists(daysUntilNoMoreTourists);
    }

    private int daysUntilNoMoreTourists(Country country, int averageTourists) {
        return country.getTourists() / averageTourists;
    }

    private void clearExistingPrediction(Country country) {
        JsonNode tourismTrend = getTourismTrend(country);
        for (JsonNode tourismTrendEntry : tourismTrend) {
            if (tourismTrendEntry.get("name").asText().equals("Voraussichtlicher Tourismus")) {
                ((ObjectNode) tourismTrendEntry).putArray("series").removeAll();
                break;
            }
        }
        country.setTourismTrend(serialize(tourismTrend));
    }

    private void addTourismPredictionEntry(ArrayNode tourismPrediction, LocalDate date, int predictedTourists) {
        ObjectNode tourismPredictionEntry = objectMapper.createObjectNode();
        tourismPredictionEntry.put("value", predictedTourists);
        tourismPredictionEntry.put("name", date.toString());
        tourismPrediction.add(tourismPredictionEntry);
    }

    private int calculatePredictedTourists(int averageTouristsPerDay, ArrayNode tourismPrediction, Country country) {
        if (!tourismPrediction.isEmpty()) {
            return tourismPrediction.get(tourismPrediction.size() - 1).get("value").asInt() - averageTouristsPerDay;
        }
        return country.getTourists();
    }

    private int calculateAverageTourists(Country country) {
        List<Tourism> tourismList = tourismService.findByTimeAfter(LocalDateTime.now().minusMonths(1));
        int totalTourists = tourismList.stream()
                .filter(tourism -> tourism.getCountryId().equals(country.getId()))
                .mapToInt(Tourism::getTouristsAmount)
                .sum();

        return (int) Math.ceil((double) totalTourists / 30);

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
}
