package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.MultiSeries;
import ch.postfinance.ccyp.testbackend.exception.JsonHandlingException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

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

    public MultiSeries[] deserializeMultiSeries(String json) {
        try {
            return objectMapper.readValue(json, MultiSeries[].class);
        } catch (JsonProcessingException je) {
            log.error("Error reading JSON", je);
            throw new RuntimeException("Error deserializing MultiSeries", je);
        }
    }
}
