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
        JsonNode rootNode = objectMapper.readTree(tourismTrend.getCountryTourismTrend());
        ArrayNode seriesArray = (ArrayNode) (rootNode.get(0)).get("series");
        ObjectNode newSeries = objectMapper.createObjectNode();
        newSeries.put("value", country.getTourists());
        newSeries.put("name", String.valueOf(LocalDate.now()));
        seriesArray.add(newSeries);
        tourismTrend.setCountryTourismTrend(objectMapper.writeValueAsString(rootNode));
    }

    public String getEmptyTourismTrend() {
        return "[{\"name\":\"Tourismusverlauf\",\"series\":[]},{\"name\":\"Voraussichtlicher Tourismus\",\"series\":[]}]";
    }

    public String serialize(Object object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }
}
