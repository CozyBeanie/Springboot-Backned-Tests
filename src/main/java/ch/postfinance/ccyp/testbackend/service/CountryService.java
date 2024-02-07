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
    private final PredictionService predictionService;

    @PersistenceContext
    private EntityManager entityManager;

    public CountryService(CountryRepository countryRepository, CountryMapper countryMapper, ObjectMapper objectMapper, PredictionService predictionService) {
        this.countryRepository = countryRepository;
        this.countryMapper = countryMapper;
        this.objectMapper = objectMapper;
        this.predictionService = predictionService;
    }

    @Scheduled(cron = "0 02 09 * * 1-5")
    public void updateAllTourismTrends() {
        List<Country> allCountries = countryRepository.findAll();
        for (Country country : allCountries) {
            addTourismToday(country);
            predictionService.updateTourismPrediction(country);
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


    private void addTourismToday(Country country) {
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
    }
}
