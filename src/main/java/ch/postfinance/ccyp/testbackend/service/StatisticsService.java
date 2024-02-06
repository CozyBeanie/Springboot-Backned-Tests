package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.PopularCountries;
import ch.postfinance.ccyp.testbackend.domain.Tourism;
import ch.postfinance.ccyp.testbackend.domain.TourismTrend;
import ch.postfinance.ccyp.testbackend.mapper.PopularCountriesMapper;
import ch.postfinance.ccyp.testbackend.mapper.TourismTrendMapper;
import ch.postfinance.ccyp.testbackend.repository.CountryRepository;
import ch.postfinance.ccyp.testbackend.repository.PopularCountriesRepository;
import ch.postfinance.ccyp.testbackend.repository.TourismTrendRepository;
import ch.postfinance.ccyp.testbackend.service.dto.PopularCountriesDTO;
import ch.postfinance.ccyp.testbackend.service.dto.TourismTrendDTO;
import com.fasterxml.jackson.core.JsonProcessingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {
    private final TourismService tourismService;
    private final PopularCountriesRepository popularCountriesRepository;
    private final TourismTrendRepository tourismTrendRepository;
    private final CountryService countryService;

    private final PopularCountriesMapper popularCountriesMapper;
    private final CountryRepository countryRepository;
    private final TourismTrendMapper tourismTrendMapper;

    private final JsonProcessingService jsonProcessingService;

    @Autowired
    public StatisticsService(TourismService tourismService, PopularCountriesRepository popularCountriesRepository, TourismTrendRepository tourismTrendRepository, CountryService countryService, PopularCountriesMapper popularCountriesMapper,
                             CountryRepository countryRepository, TourismTrendMapper tourismTrendMapper, JsonProcessingService jsonProcessingService) {
        this.tourismService = tourismService;
        this.popularCountriesRepository = popularCountriesRepository;
        this.tourismTrendRepository = tourismTrendRepository;
        this.countryService = countryService;
        this.popularCountriesMapper = popularCountriesMapper;
        this.countryRepository = countryRepository;
        this.tourismTrendMapper = tourismTrendMapper;
        this.jsonProcessingService = jsonProcessingService;
    }

    public PopularCountriesDTO getMostPopularCountries() {
        PopularCountries popularCountries = popularCountriesRepository.findFirstByOrderByTimeDesc();
        return popularCountriesMapper.toDto(popularCountries);
    }

    public Optional<TourismTrendDTO> getTourismTrendByCountryId(Long countryId) {
        Optional<TourismTrend> tourismTrendOptional = tourismTrendRepository.findTourismTrendByCountryId(countryId);
        return tourismTrendOptional.map(tourismTrendMapper::toDto);
    }

    @Scheduled(cron = "0 52 11 * * 1-5")
    public void saveAllTourismToday() throws JsonProcessingException {
        List<Country> allCountries = countryRepository.findAll();
        for (Country country : allCountries) {
            saveCountryTourismToday(country);
        }
    }

    @Scheduled(cron = "0 52 11 * * 1-5")
    public void prepareMostPopularCountriesData() throws JsonProcessingException {
        List<Tourism> tourists = getTourismFromLastMonth();
        List<Map<String, Object>> touristsByCountry = createTouristsByCountry(tourists);
        savePopularCountriesData(touristsByCountry);
    }

    private void saveCountryTourismToday(Country country) throws JsonProcessingException {
        TourismTrend tourismTrend = getTourismTrend(country.getId());
        tourismTrend.setCountryId(country.getId());
        jsonProcessingService.addTodaysTouristsToTourismTrend(tourismTrend, country);
        jsonProcessingService.addTourismPrediction(tourismTrend);
        tourismTrendRepository.save(tourismTrend);
    }


    private TourismTrend getTourismTrend(Long countryId) {
        Optional<TourismTrend> existingTourismTrend = tourismTrendRepository.findTourismTrendByCountryId(countryId);
        if (existingTourismTrend.isPresent()) {
            return existingTourismTrend.get();
        } else {
            TourismTrend newTourismTrend = new TourismTrend();
            newTourismTrend.setCountryId(countryId);
            newTourismTrend.setCountryTourismTrend(jsonProcessingService.getEmptyTourismTrend());
            return newTourismTrend;
        }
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

    private void savePopularCountriesData(List<Map<String, Object>> touristsByCountry) throws JsonProcessingException {
        PopularCountries popularCountries = new PopularCountries();
        popularCountries.setTime(LocalDateTime.now());
        popularCountries.setTouristsByCountry(jsonProcessingService.serialize(touristsByCountry));
        popularCountriesRepository.save(popularCountries);
    }
}
