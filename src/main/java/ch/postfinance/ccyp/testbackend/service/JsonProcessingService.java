package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.MultiSeries;
import ch.postfinance.ccyp.testbackend.exception.JsonHandlingException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class JsonProcessingService {

    private final ObjectMapper objectMapper;

    public JsonProcessingService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String serialize(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException je) {
            log.error("Error writing JSON", je);
            throw new JsonHandlingException(je);
        }
    }

    public ObjectNode createJsonObject() {
        return objectMapper.createObjectNode();
    }

    public ArrayNode extractJsonArrayFromTourismTrend(JsonNode tourismTrend, int index) {
        return (ArrayNode) (tourismTrend.get(index)).get("series");
    }

    public JsonNode readLastValueFromJsonArray(ArrayNode jsonArray) {
        return jsonArray.get(jsonArray.size() - 1).get("value");
    }


    public void clearTourismTrendSeries(Country country, String seriesName) {
        JsonNode tourismTrend = parseJsonTreeFromString(country.getTourismTrend());
        for (JsonNode tourismTrendEntry : tourismTrend) {
            if (tourismTrendEntry.get("name").asText().equals(seriesName)) {
                ((ObjectNode) tourismTrendEntry).putArray("series").removeAll();
                break;
            }
        }
        country.setTourismTrend(serialize(tourismTrend));
    }

    public void addEntryToJsonObject(ObjectNode jsonObject, int value, String name) {
        jsonObject.put("value", value);
        jsonObject.put("name", name);
    }

    public JsonNode parseJsonTreeFromString(String jsonString) {
        try {
            return objectMapper.readTree(jsonString);
        } catch (JsonProcessingException e) {
            log.error("Error reading JSON", e);
            throw new JsonHandlingException(e);
        }
    }

    public MultiSeries[] deserializeMultiSeries(String json) {
        try {
            return objectMapper.readValue(json, MultiSeries[].class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error deserializing MultiSeries", e);
        }
    }

}
