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
        PopularCountriesData popularCountriesData = popularCountriesDataRepository.findFirstByNameOrderByTimeDesc("Most Popular Countries");
        return popularCountriesDataMapper.toDto(popularCountriesData);
    }

    @Scheduled(cron = "0 40 15 * * 1-5")
    public void prepareMostPopularCountriesData() throws JsonProcessingException {
        List<TouristGroup> tourists = touristGroupService.findByTimeAfter(LocalDateTime.now().minusMonths(1));
        int totalTourists = calculateTotalTourists(tourists);
        List<Map<String, Object>> chartData = createChartData(tourists, totalTourists);
        List<Map<String, Object>> touristsByCountry = createTouristsByCountry(tourists);
        savePopularCountriesData(chartData, totalTourists, touristsByCountry);
    }

    private int calculateTotalTourists(List<TouristGroup> tourists) {
        int totalTourists = 0;
        for (TouristGroup touristGroup : tourists) {
            totalTourists += touristGroup.getGroupSize();
        }
        return totalTourists;
    }

    private List<Map<String, Object>> createChartData(List<TouristGroup> tourists, int totalTourists) {
        Map<String, Integer> countryTouristsMap = tourists.stream()
                .collect(Collectors.groupingBy(
                        touristGroup -> String.valueOf(touristGroup.getCountryId()),
                        Collectors.summingInt(TouristGroup::getGroupSize)
                ));

        List<Map<String, Object>> chartData = countryTouristsMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(10)
                .map(entry -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("name", getNameByKey(entry.getKey()));
                    data.put("value", Math.round((double) entry.getValue() / totalTourists * 10000.0) / 100.0);
                    return data;
                })
                .collect(Collectors.toList());

        return addRestCountries(chartData);
    }

    private List<Map<String, Object>> addRestCountries(List<Map<String, Object>> chartData) {
        double topChartDataPercentage = chartData.stream()
                .mapToDouble(entry -> (double) entry.get("value"))
                .sum();
        double missingPercentage = 100.00 - topChartDataPercentage;

        Map<String, Object> restData = new HashMap<>();
        restData.put("name", "Rest");
        restData.put("value", Math.round(missingPercentage * 100.0) / 100.0);
        chartData.add(restData);
        return chartData;
    }

    private List<Map<String, Object>> createTouristsByCountry(List<TouristGroup> tourists) {
        Map<String, Integer> countryTouristsMap = tourists.stream()
                .collect(Collectors.groupingBy(
                        touristGroup -> String.valueOf(touristGroup.getCountryId()),
                        Collectors.summingInt(TouristGroup::getGroupSize)
                ));

        return countryTouristsMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(10)
                .map(entry -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("country", getNameByKey(entry.getKey()));
                    data.put("tourists", entry.getValue());
                    return data;
                })
                .collect(Collectors.toList());
    }

    private String getNameByKey(String key) {
        return "rest".equals(key) ? key : countryService.getCountryByIdWithLock(Long.parseLong(key)).getName();
    }


    private void savePopularCountriesData(List<Map<String, Object>> chartData, int totalTourists, List<Map<String, Object>> touristsByCountry) throws JsonProcessingException {
        PopularCountriesData popularCountriesData = new PopularCountriesData();
        popularCountriesData.setChartData(objectMapper.writeValueAsString(chartData));
        popularCountriesData.setTime(LocalDateTime.now());
        popularCountriesData.setTotalTourists(totalTourists);
        popularCountriesData.setTouristsByCountry(objectMapper.writeValueAsString(touristsByCountry));
        popularCountriesData.setName("Most Popular Countries");
        popularCountriesDataRepository.save(popularCountriesData);
    }
}
