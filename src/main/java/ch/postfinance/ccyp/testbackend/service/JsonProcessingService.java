package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.TourismTrend;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class JsonProcessingService {
    private final ObjectMapper objectMapper;

    @Autowired
    public JsonProcessingService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void addTodaysTouristsToTourismTrend (TourismTrend tourismTrend, Country country) throws JsonProcessingException {
        JsonNode countryTourismTrend = objectMapper.readTree(tourismTrend.getCountryTourismTrend());
        ArrayNode previousTourismData = (ArrayNode) (countryTourismTrend.get(0)).get("series");
        ObjectNode previousTourismDataEntry = objectMapper.createObjectNode();
        previousTourismDataEntry.put("value", country.getTourists());
        previousTourismDataEntry.put("name", String.valueOf(LocalDate.now()));
        previousTourismData.add(previousTourismDataEntry);
        tourismTrend.setCountryTourismTrend(objectMapper.writeValueAsString(countryTourismTrend));
    }

    public void addTourismPrediction(TourismTrend tourismTrend) throws JsonProcessingException {
        clearTourismPrediction(tourismTrend);
        JsonNode countryTourismTrend = objectMapper.readTree(tourismTrend.getCountryTourismTrend());
        ArrayNode predictedTourismData = (ArrayNode) countryTourismTrend.get(1).get("series");
        ArrayNode previousTourismData = (ArrayNode) countryTourismTrend.get(0).get("series");
        LocalDate date = LocalDate.now();
        int averageTouristsPerDay = calculateAverageTourists((ArrayNode) countryTourismTrend.get(0).get("series"));
        int daysUntil100Tourists = getDaysUntil100Tourists(previousTourismData.get(previousTourismData.size() - 1).get("value").asInt(), averageTouristsPerDay);

        for (int day = 1; day <= daysUntil100Tourists; day++) {
            int predictedTourists = calculatePredictedTourists(averageTouristsPerDay, predictedTourismData, previousTourismData);
            addPredictedTourismData(predictedTourismData, date, predictedTourists);
            date = date.plusDays(1);
        }

        addPredictedTourismData(predictedTourismData, date, 100);

        tourismTrend.setCountryTourismTrend(serialize(countryTourismTrend));
        tourismTrend.setDaysUntil100(predictedTourismData.size() - 1);
    }

    private int calculateAverageTourists(ArrayNode previousTourismData) {
        int totalTourists = 0;
        int daysToConsider = Math.min(previousTourismData.size(), 30);

        for (int i = previousTourismData.size() - 1; i >= previousTourismData.size() - daysToConsider; i--) {
            JsonNode entry = previousTourismData.get(i);
            int tourists = entry.get("value").asInt();
            totalTourists += tourists;
        }

        return totalTourists / daysToConsider;
    }

    private int calculatePredictedTourists(int averageTouristsPerDay, ArrayNode predictedTourismData, ArrayNode previousTourismData) {
        if (!predictedTourismData.isEmpty()) {
            return averageTouristsPerDay + predictedTourismData.get(predictedTourismData.size() - 1).get("value").asInt();
        }
        else {
            return previousTourismData.get(previousTourismData.size() - 1).get("value").asInt();
        }
    }

    private int getDaysUntil100Tourists(int touristsToday, int averageTouristsPerDay) {
        if (touristsToday >= 100) {
            return 0;
        }
        int remainingTourists = 100 - touristsToday;
        return(int) Math.ceil((double) remainingTourists / averageTouristsPerDay);
    }


    private void addPredictedTourismData(ArrayNode predictedTourismData, LocalDate date, int predictedTourists) {
        ObjectNode predictedTourismDataEntry = objectMapper.createObjectNode();
        predictedTourismDataEntry.put("value", predictedTourists);
        predictedTourismDataEntry.put("name", date.toString());
        predictedTourismData.add(predictedTourismDataEntry);
    }

    private void clearTourismPrediction(TourismTrend tourismTrend) throws JsonProcessingException {
        JsonNode rootNode = objectMapper.readTree(tourismTrend.getCountryTourismTrend());
        for (JsonNode node : rootNode) {
            if (node.has("name") && "Voraussichtlicher Tourismus".equals(node.get("name").asText())) {
                ((ObjectNode) node).putArray("series").removeAll();
                break;
            }
        }

        tourismTrend.setCountryTourismTrend(serialize(rootNode));
    }

    public String getEmptyTourismTrend() {
        return "[{\"name\":\"Tourismusverlauf\",\"series\":[]},{\"name\":\"Voraussichtlicher Tourismus\",\"series\":[]}]";
    }

    public String serialize(Object object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }
}
