package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.PopularCountriesData;
import ch.postfinance.ccyp.testbackend.domain.TouristGroup;
import ch.postfinance.ccyp.testbackend.mapper.PopularCountriesDataMapper;
import ch.postfinance.ccyp.testbackend.repository.PopularCountriesDataRepository;
import ch.postfinance.ccyp.testbackend.service.dto.PopularCountriesDataDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {
    private final TouristGroupService touristGroupService;
    private final PopularCountriesDataRepository popularCountriesDataRepository;
    private final CountryService countryService;
    private final ObjectMapper objectMapper;
    private final PopularCountriesDataMapper popularCountriesDataMapper;

    @Autowired
    public StatisticsService(TouristGroupService touristGroupService, PopularCountriesDataRepository popularCountriesDataRepository, CountryService countryService, ObjectMapper objectMapper, PopularCountriesDataMapper popularCountriesDataMapper) {
        this.touristGroupService = touristGroupService;
        this.popularCountriesDataRepository = popularCountriesDataRepository;
        this.countryService = countryService;
        this.objectMapper = objectMapper;
        this.popularCountriesDataMapper = popularCountriesDataMapper;
    }

    public PopularCountriesDataDTO getMostPopularCountries() {
        PopularCountriesData popularCountriesData = popularCountriesDataRepository.findFirstByOrderByTimeDesc();
        return popularCountriesDataMapper.toDto(popularCountriesData);
    }

    @Scheduled(cron = "0 03 17 * * 1-5")
    public void prepareMostPopularCountriesData() throws JsonProcessingException {
        List<TouristGroup> tourists = touristGroupService.findByTimeAfter(LocalDateTime.now().minusMonths(1));
        List<Map<String, Object>> touristsByCountry = createTouristsByCountry(tourists);
        savePopularCountriesData(touristsByCountry);
    }

    private int calculateTotalTourists(List<TouristGroup> tourists) {
        int totalTourists = 0;
        for (TouristGroup touristGroup : tourists) {
            totalTourists += touristGroup.getGroupSize();
        }
        return totalTourists;
    }

    private List<Map<String, Object>> createTouristsByCountry(List<TouristGroup> tourists) {
        Map<String, Integer> countryTouristsMap = tourists.stream()
                .collect(Collectors.groupingBy(
                        touristGroup -> String.valueOf(touristGroup.getCountryId()),
                        Collectors.summingInt(TouristGroup::getGroupSize)
                ));

        List<Map<String, Object>> touristsByCountry = countryTouristsMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(10)
                .map(entry -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("name", getNameByKey(entry.getKey()));
                    data.put("value", entry.getValue());
                    return data;
                })
                .collect(Collectors.toList());
        return addRest(touristsByCountry, calculateTotalTourists(tourists));
    }

    private List<Map<String, Object>> addRest(List<Map<String, Object>> touristsByCountry, int totalTourists) {
        int totalTop10Tourists = touristsByCountry.stream()
                .mapToInt(entry -> (int) entry.get("value"))
                .sum();

        int restTourists = totalTourists - totalTop10Tourists;
        Map<String, Object> restEntry = new HashMap<>();
        restEntry.put("name", "Rest");
        restEntry.put("value", restTourists);
        touristsByCountry.add(restEntry);
        return touristsByCountry;
    }

    private String getNameByKey(String key) {
        return "rest".equals(key) ? key : countryService.getCountryByIdWithLock(Long.parseLong(key)).getName();
    }

    private void savePopularCountriesData(List<Map<String, Object>> touristsByCountry) throws JsonProcessingException {
        PopularCountriesData popularCountriesData = new PopularCountriesData();
        popularCountriesData.setTime(LocalDateTime.now());
        popularCountriesData.setTouristsByCountry(objectMapper.writeValueAsString(touristsByCountry));
        popularCountriesDataRepository.save(popularCountriesData);
    }
}
