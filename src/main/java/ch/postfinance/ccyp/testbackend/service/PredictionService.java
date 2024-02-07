package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.exception.JsonHandlingException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@Slf4j
public class PredictionService {
    private final ObjectMapper objectMapper;

    public PredictionService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void updateTourismPrediction(Country country) {
        clearExistingPrediction(country);
        JsonNode tourismTrend = getTourismTrend(country);
        ArrayNode tourismPrediction = (ArrayNode) tourismTrend.get(1).get("series");
        ArrayNode tourismHistory = (ArrayNode) tourismTrend.get(0).get("series");
        LocalDate date = LocalDate.now();
        int averageTouristsPerDay = calculateAverageTourists(tourismHistory);
        if (averageTouristsPerDay == 0) {
            return;
        }
        int daysUntil100Tourists = getDaysUntil100Tourists(country.getTourists(), averageTouristsPerDay);

        for (int days = 1; days <= daysUntil100Tourists; days++) {
            int predictedTourists = calculatePredictedTourists(averageTouristsPerDay, tourismPrediction, country);
            addTourismPredictionEntry(tourismPrediction, date, predictedTourists);
            date = date.plusDays(1);
        }
        addTourismPredictionEntry(tourismPrediction, date, 100);
        country.setTourismTrend(serialize(tourismTrend));
        country.setDaysUntil100Tourists(tourismPrediction.size() - 1);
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
            return averageTouristsPerDay + tourismPrediction.get(tourismPrediction.size() - 1).get("value").asInt();
        }
        return country.getTourists();
    }

    private int getDaysUntil100Tourists(int touristsSoFar, int averageTouristsPerDay) {
        if (touristsSoFar >= 100) {
            return 0;
        }
        int remainingTourists = 100 - touristsSoFar;
        return (int) Math.ceil((double) remainingTourists / averageTouristsPerDay);
    }

    private int calculateAverageTourists(ArrayNode tourismHistory) {
        int totalTourists = 0;
        int daysToConsider = Math.min(tourismHistory.size(), 30);
        for (int i = tourismHistory.size() - 1; i >= tourismHistory.size() - daysToConsider; i--) {
            int tourists = tourismHistory.get(i).get("value").asInt();
            totalTourists += tourists;
        }
        return totalTourists / daysToConsider;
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
