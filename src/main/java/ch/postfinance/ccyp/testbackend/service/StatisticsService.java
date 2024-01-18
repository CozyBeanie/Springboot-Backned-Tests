package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.PopularCountriesData;
import ch.postfinance.ccyp.testbackend.domain.TouristGroup;
import ch.postfinance.ccyp.testbackend.mapper.PopularCountriesDataMapper;
import ch.postfinance.ccyp.testbackend.repository.PopularCountriesDataRepository;
import ch.postfinance.ccyp.testbackend.service.dto.PopularCountriesDataDTO;
import ch.postfinance.ccyp.testbackend.service.dto.TourismHistoryDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

    public TourismHistoryDTO getTourismHistoryById(Long id) throws JsonProcessingException {
        List<TouristGroup> tourists = getTourismFromLastMonth();
        return createTourismHistory(tourists, id);
    }

    @Scheduled(cron = "0 10 13 * * 1-5")
    public void prepareMostPopularCountriesData() throws JsonProcessingException {
        List<TouristGroup> tourists = getTourismFromLastMonth();
        List<Map<String, Object>> touristsByCountry = createTouristsByCountry(tourists);
        savePopularCountriesData(touristsByCountry);
    }

    private List<TouristGroup> getTourismFromLastMonth() {
        return touristGroupService.findByTimeAfter(LocalDateTime.now().minusMonths(1));
    }

    private int calculateTotalTourists(List<TouristGroup> tourists) {
        int totalTourists = 0;
        for (TouristGroup touristGroup : tourists) {
            totalTourists += touristGroup.getGroupSize();
        }
        return totalTourists;
    }

    private TourismHistoryDTO createTourismHistory(List<TouristGroup> tourists, Long countryId) throws JsonProcessingException {
        List<Map<String, String>> tourismDataList = tourists.stream()
                .filter(group -> group.getCountryId().equals(countryId))
                .map(group -> Map.of(
                        "value", String.valueOf(group.getGroupSize()),
                        "name", group.getTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"))
                ))
                .sorted(Comparator.comparing(m -> LocalDateTime.parse(m.get("name"), DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"))))
                .toList();

            String tourismHistory = objectMapper.writeValueAsString(List.of(
                    Map.of("name", countryService.getCountryByIdWithLock(countryId).getName(), "series", tourismDataList)
            ));
            TourismHistoryDTO tourismHistoryDTO = new TourismHistoryDTO();
            tourismHistoryDTO.setTourismHistory(tourismHistory);
            return tourismHistoryDTO;
    }


    private List<Map<String, Object>> createTouristsByCountry(List<TouristGroup> tourists) {
        Map<String, Integer> countryTouristsTotal = groupTouristsByCountry(tourists);
        List<Map<String, Object>> touristsByCountry = getTop10Countries(countryTouristsTotal);
        return addRest(touristsByCountry, calculateTotalTourists(tourists));
    }

    private Map<String, Integer> groupTouristsByCountry(List<TouristGroup> tourists) {
        return tourists.stream()
                .collect(Collectors.groupingBy(
                        touristGroup -> String.valueOf(touristGroup.getCountryId()),
                        Collectors.summingInt(TouristGroup::getGroupSize)
                ));
    }

    private List<Map<String, Object>> getTop10Countries (Map<String, Integer> countryTouristsTotal) {
        return countryTouristsTotal.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(10)
                .map(entry -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("name", getNameByKey(entry.getKey()));
                    data.put("value", entry.getValue());
                    return data;
                })
                .collect(Collectors.toList());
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
