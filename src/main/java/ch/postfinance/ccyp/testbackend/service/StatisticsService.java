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

    @Scheduled(cron = "0 52 14 * * 1-5")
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
        return tourists.stream()
                .collect(Collectors.groupingBy(TouristGroup::getCountryId, Collectors.summingInt(TouristGroup::getGroupSize)))
                .entrySet().stream()
                .map(entry -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("name", countryService.getCountryByIdWithLock(entry.getKey()).getName());
                    data.put("value", Math.round((double) entry.getValue() / totalTourists * 10000.0) / 100.0);
                    return data;
                }).toList();
    }

    private List<Map<String, Object>> createTouristsByCountry(List<TouristGroup> tourists) {
        return tourists.stream()
                .collect(Collectors.groupingBy(TouristGroup::getCountryId, Collectors.summingInt(TouristGroup::getGroupSize)))
                .entrySet().stream()
                .map(entry -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("country", countryService.getCountryByIdWithLock(entry.getKey()).getName());
                    data.put("tourists", entry.getValue());
                    return data;
                }).toList();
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
