package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.exception.JsonHandlingException;
import ch.postfinance.ccyp.testbackend.mapper.CountryMapper;
import ch.postfinance.ccyp.testbackend.repository.CountryRepository;
import ch.postfinance.ccyp.testbackend.service.dto.CountryDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CountryService {
    private static final String EMPTY_TOURISM_TREND = "[{\"name\":\"Tourismusverlauf\",\"series\":[]},{\"name\":\"Voraussichtlicher Tourismus\",\"series\":[]}]";
    private final CountryRepository countryRepository;
    private final CountryMapper countryMapper;

    private final ObjectMapper objectMapper;

    @PersistenceContext
    private EntityManager entityManager;

    public CountryService(CountryRepository countryRepository, CountryMapper countryMapper, ObjectMapper objectMapper) {
        this.countryRepository = countryRepository;
        this.countryMapper = countryMapper;
        this.objectMapper = objectMapper;
    }

    @Scheduled(cron = "0 45 17 * * 1-5")
    public void updateAllTourismTrends() {
        List<Country> allCountries = countryRepository.findAll();
        for (Country country : allCountries) {
            addTourismToday(country);
            updateTourismPrediction(country);
            countryRepository.save(country);
        }
    }

    public List<CountryDTO> findAll() {
        return countryRepository.findAll().stream().map(countryMapper::toDto).collect(Collectors.toList());
    }

    public CountryDTO findById(Long id) {
        Country country = countryRepository.findById(id).orElseThrow();
        return countryMapper.toDto(country);
    }

    public CountryDTO create(CountryDTO articleDTO) {
        Country country = countryMapper.toEntity(articleDTO);
        country.setTourists(0);
        country.setDaysUntil100Tourists(0);
        country.setTourismTrend(EMPTY_TOURISM_TREND);
        Country savedCountry = countryRepository.save(country);
        return countryMapper.toDto(savedCountry);
    }

    public CountryDTO update(Long id, CountryDTO countryDTO) {
        Country country = countryRepository.findById(id).orElseThrow();
        country.setName(countryDTO.getName());
        country.setCapital(countryDTO.getCapital());
        country.setCurrency(countryDTO.getCurrency());
        country.setFlag(countryDTO.getFlag());

        return countryMapper.toDto(countryRepository.save(country));
    }
    public void delete(Long id) {
        countryRepository.deleteById(id);
    }

    @Transactional
    public void updateTourists(Long countryId, int tourists) {
        Country country = getCountryByIdWithLock(countryId);
        country.setTourists(tourists);
        countryRepository.save(country);
    }

    @Transactional
    public Country getCountryByIdWithLock(Long id) {
        return entityManager.find(Country.class, id, LockModeType.PESSIMISTIC_WRITE);
    }


    private void addTourismToday(Country country)  {
        JsonNode tourismTrend = getTourismTrend(country);
        ArrayNode tourismHistory = (ArrayNode) (tourismTrend.get(0)).get("series");
        ObjectNode tourismHistoryEntry = objectMapper.createObjectNode();
        tourismHistoryEntry.put("value", country.getTourists());
        tourismHistoryEntry.put("name", String.valueOf(LocalDate.now()));
        tourismHistory.add(tourismHistoryEntry);
        country.setTourismTrend(serialize(tourismTrend));
    }

    private void updateTourismPrediction(Country country) {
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
