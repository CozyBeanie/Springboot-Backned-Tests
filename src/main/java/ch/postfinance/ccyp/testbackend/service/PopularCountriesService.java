package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.PopularCountries;
import ch.postfinance.ccyp.testbackend.domain.Tourism;
import ch.postfinance.ccyp.testbackend.exception.JsonHandlingException;
import ch.postfinance.ccyp.testbackend.mapper.PopularCountriesMapper;
import ch.postfinance.ccyp.testbackend.repository.PopularCountriesRepository;
import ch.postfinance.ccyp.testbackend.service.dto.PopularCountriesDTO;
import com.fasterxml.jackson.core.JsonProcessingException;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PopularCountriesService {
    private final TourismService tourismService;
    private final PopularCountriesRepository popularCountriesRepository;
    private final CountryService countryService;
    private final PopularCountriesMapper popularCountriesMapper;
    private final ObjectMapper objectMapper;

    @Autowired
    public PopularCountriesService(TourismService tourismService, PopularCountriesRepository popularCountriesRepository, CountryService countryService, PopularCountriesMapper popularCountriesMapper,
                                   ObjectMapper objectMapper) {
        this.tourismService = tourismService;
        this.popularCountriesRepository = popularCountriesRepository;
        this.countryService = countryService;
        this.popularCountriesMapper = popularCountriesMapper;
        this.objectMapper = objectMapper;
    }

    public PopularCountriesDTO getMostPopularCountries() {
        PopularCountries popularCountries = popularCountriesRepository.findFirstByOrderByTimeDesc();
        return popularCountriesMapper.toDto(popularCountries);
    }

    @Scheduled(cron = "0 35 14 * * 1-5")
    public void prepareMostPopularCountriesData() {
        List<Tourism> tourists = getTourismFromLastMonth();
        List<Map<String, Object>> touristsByCountry = createTouristsByCountry(tourists);
        savePopularCountriesData(touristsByCountry);
    }

    private List<Tourism> getTourismFromLastMonth() {
        return tourismService.findByTimeAfter(LocalDateTime.now().minusMonths(1));
    }

    private int calculateTotalTourists(List<Tourism> tourists) {
        int totalTourists = 0;
        for (Tourism tourism : tourists) {
            totalTourists += tourism.getTouristsAmount();
        }
        return totalTourists;
    }

    private List<Map<String, Object>> createTouristsByCountry(List<Tourism> tourists) {
        Map<String, Integer> countryTouristsTotal = groupTouristsByCountry(tourists);
        List<Map<String, Object>> touristsByCountry = getTop10Countries(countryTouristsTotal);
        addRest(touristsByCountry, calculateTotalTourists(tourists));
        return touristsByCountry;
    }

    private Map<String, Integer> groupTouristsByCountry(List<Tourism> tourists) {
        return tourists.stream()
                .collect(Collectors.groupingBy(
                        tourism -> String.valueOf(tourism.getCountryId()),
                        Collectors.summingInt(Tourism::getTouristsAmount)
                ));
    }

    private List<Map<String, Object>> getTop10Countries(Map<String, Integer> countryTouristsTotal) {
        return countryTouristsTotal.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(10)
                .map(entry -> {
                    Map<String, Object> countryTourists = new HashMap<>();
                    countryTourists.put("name", getNameByKey(entry.getKey()));
                    countryTourists.put("value", entry.getValue());
                    return countryTourists;
                })
                .collect(Collectors.toList());
    }

    private int getTotalTop10Tourists(List<Map<String, Object>> top10Countries) {
        return top10Countries.stream()
                .mapToInt(entry -> (int) entry.get("value"))
                .sum();
    }

    private void addRest(List<Map<String, Object>> touristsByCountry, int totalTourists) {
        int restTourists = totalTourists - getTotalTop10Tourists(touristsByCountry);
        Map<String, Object> restEntry = new HashMap<>();
        restEntry.put("name", "Rest");
        restEntry.put("value", restTourists);
        touristsByCountry.add(restEntry);
    }

    private String getNameByKey(String key) {
        return "rest".equals(key) ? key : countryService.getCountryByIdWithLock(Long.parseLong(key)).getName();
    }

    private void savePopularCountriesData(List<Map<String, Object>> touristsByCountry) {
        PopularCountries popularCountries = new PopularCountries();
        popularCountries.setTime(LocalDateTime.now());
        try {
            popularCountries.setTouristsByCountry(objectMapper.writeValueAsString(touristsByCountry));
        } catch (JsonProcessingException je) {
            log.error("Error writing JSON", je);
            throw new JsonHandlingException(je);
        }

        popularCountriesRepository.save(popularCountries);
    }
}
