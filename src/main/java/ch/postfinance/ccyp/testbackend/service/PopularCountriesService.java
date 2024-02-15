package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.PopularCountries;
import ch.postfinance.ccyp.testbackend.domain.Tourism;
import ch.postfinance.ccyp.testbackend.mapper.PopularCountriesMapper;
import ch.postfinance.ccyp.testbackend.repository.PopularCountriesRepository;
import ch.postfinance.ccyp.testbackend.service.dto.PopularCountriesDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PopularCountriesService {
    private final TourismService tourismService;
    private final PopularCountriesRepository popularCountriesRepository;
    private final CountryService countryService;
    private final PopularCountriesMapper popularCountriesMapper;
    private final JsonProcessingService jsonProcessingService;

    @Autowired
    public PopularCountriesService(TourismService tourismService, PopularCountriesRepository popularCountriesRepository, CountryService countryService, PopularCountriesMapper popularCountriesMapper, JsonProcessingService jsonProcessingService) {
        this.tourismService = tourismService;
        this.popularCountriesRepository = popularCountriesRepository;
        this.countryService = countryService;
        this.popularCountriesMapper = popularCountriesMapper;
        this.jsonProcessingService = jsonProcessingService;
    }

    public PopularCountriesDTO getMostPopularCountries() {
        PopularCountries popularCountries = popularCountriesRepository.findFirstByOrderByTimeDesc();
        return popularCountriesMapper.toDto(popularCountries);
    }

    @Scheduled(cron = "0 06 16 * * 1-5")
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
        List<Map<String, Object>> touristsByCountry = groupTouristsByCountry(tourists);
        addRest(touristsByCountry, calculateTotalTourists(tourists));
        return touristsByCountry;
    }

    private List<Map<String, Object>> groupTouristsByCountry(List<Tourism> tourists) {
        return tourists.stream()
                .collect(Collectors.groupingBy(
                        tourism -> countryService.getCountryByIdWithLock(tourism.getCountryId()).getName(),
                        Collectors.summingInt(Tourism::getTouristsAmount)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(10)
                .map(entry -> Map.<String, Object>of("name", entry.getKey(), "value", entry.getValue()))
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

    private void savePopularCountriesData(List<Map<String, Object>> touristsByCountry) {
        PopularCountries popularCountries = new PopularCountries();
        popularCountries.setTime(LocalDateTime.now());
        popularCountries.setTouristsByCountry(jsonProcessingService.serialize(touristsByCountry));
        popularCountriesRepository.save(popularCountries);
    }
}
