package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.PopularCountries;
import ch.postfinance.ccyp.testbackend.domain.SingleSeries;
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

    @Scheduled(cron = "0 32 10 * * 1-5")
    public void prepareMostPopularCountries() {
        List<SingleSeries> singleSeriesList = createSingleSeriesFromTourism(getTourismFromLastMonth());
        savePopularCountriesData(singleSeriesList);
    }

    private List<Tourism> getTourismFromLastMonth() {
        return tourismService.findByTimeAfter(LocalDateTime.now().minusMonths(1));
    }

    private List<SingleSeries> createSingleSeriesFromTourism(List<Tourism> tourismList) {
        Map<String, Integer> countryTourismMap = groupByCountry(tourismList);
        List<SingleSeries> singleSeriesList = createSingleSeriesList(countryTourismMap);
        int totalTourists = calculateTotalTourists(tourismList);
        addRestSeries(singleSeriesList, totalTourists);
        return singleSeriesList;
    }

    private List<SingleSeries> createSingleSeriesList(Map<String, Integer> countryTourismMap) {
        return countryTourismMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(10)
                .map(entry -> new SingleSeries(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    private int calculateTotalTourists(List<Tourism> tourismList) {
        return tourismList.stream().mapToInt(Tourism::getTouristsAmount).sum();
    }

    private void addRestSeries(List<SingleSeries> singleSeriesList, int totalTourists) {
        int totalTop10Tourists = singleSeriesList.stream().mapToInt(SingleSeries::getValue).sum();
        int restTourists = totalTourists - totalTop10Tourists;
        if (restTourists > 0) {
            singleSeriesList.add(new SingleSeries("Rest", restTourists));
        }
    }

    private Map<String, Integer> groupByCountry(List<Tourism> tourismList) {
        Map<String, Integer> countryTourismMap = new HashMap<>();
        for (Tourism tourism : tourismList) {
            String countryName = countryService.getCountryByIdWithLock(tourism.getCountryId()).getName();
            countryTourismMap.put(countryName, countryTourismMap.getOrDefault(countryName, 0) + tourism.getTouristsAmount());
        }
        return countryTourismMap;
    }

    private void savePopularCountriesData(List<SingleSeries> singleSeriesList) {
        PopularCountries popularCountries = new PopularCountries();
        popularCountries.setTime(LocalDateTime.now());
        popularCountries.setTouristsByCountry(jsonProcessingService.serialize(singleSeriesList));
        popularCountriesRepository.save(popularCountries);
    }
}
