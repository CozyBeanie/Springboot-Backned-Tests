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
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {
    private final TourismService tourismService;
    private final PopularCountriesRepository popularCountriesRepository;
    private final TourismTrendRepository tourismTrendRepository;
    private final CountryService countryService;
    private final ObjectMapper objectMapper;
    private final PopularCountriesMapper popularCountriesMapper;
    private final CountryRepository countryRepository;
    private final TourismTrendMapper tourismTrendMapper;

    @Autowired
    public StatisticsService(TourismService tourismService, PopularCountriesRepository popularCountriesRepository, TourismTrendRepository tourismTrendRepository, CountryService countryService, ObjectMapper objectMapper, PopularCountriesMapper popularCountriesMapper,
                             CountryRepository countryRepository, TourismTrendMapper tourismTrendMapper) {
        this.tourismService = tourismService;
        this.popularCountriesRepository = popularCountriesRepository;
        this.tourismTrendRepository = tourismTrendRepository;
        this.countryService = countryService;
        this.objectMapper = objectMapper;
        this.popularCountriesMapper = popularCountriesMapper;
        this.countryRepository = countryRepository;
        this.tourismTrendMapper = tourismTrendMapper;
    }

    public PopularCountriesDTO getMostPopularCountries() {
        PopularCountries popularCountries = popularCountriesRepository.findFirstByOrderByTimeDesc();
        return popularCountriesMapper.toDto(popularCountries);
    }

    public Optional<TourismTrendDTO> getTourismTrendByCountryId(Long countryId) {
        Optional<TourismTrend> tourismTrendOptional = tourismTrendRepository.findTourismTrendByCountryId(countryId);
        return tourismTrendOptional.map(tourismTrendMapper::toDto);
    }

    @Scheduled(cron = "0 47 10 * * 1-5")
    public void saveAllTourismToday() throws JsonProcessingException {
        List<Country> allCountries = countryRepository.findAll();
        for (Country country : allCountries) {
            saveCountryTourismToday(country);
        }
    }

    @Scheduled(cron = "0 10 13 * * 1-5")
    public void prepareMostPopularCountriesData() throws JsonProcessingException {
        List<Tourism> tourists = getTourismFromLastMonth();
        List<Map<String, Object>> touristsByCountry = createTouristsByCountry(tourists);
        savePopularCountriesData(touristsByCountry);
    }

    private void saveCountryTourismToday(Country country) throws JsonProcessingException {
        TourismTrend tourismTrend = getTourismTrend(country.getId());
        tourismTrend.setCountryId(country.getId());
        addTodaysTouristsToTourismTrend(tourismTrend, country);
        addTourismPrediction(tourismTrend);
        tourismTrendRepository.save(tourismTrend);
    }

    private void addTodaysTouristsToTourismTrend(TourismTrend tourismTrend, Country country) throws JsonProcessingException {
        JsonNode rootNode = objectMapper.readTree(tourismTrend.getCountryTourismTrend());
        ArrayNode seriesArray = (ArrayNode) (rootNode.get(0)).get("series");
        ObjectNode newSeries = objectMapper.createObjectNode();
        newSeries.put("value", country.getTourists());
        newSeries.put("name", String.valueOf(LocalDate.now()));
        seriesArray.add(newSeries);
        tourismTrend.setCountryTourismTrend(objectMapper.writeValueAsString(rootNode));
    }

    private TourismTrend getTourismTrend(Long countryId) {
        Optional<TourismTrend> existingTourismTrend = tourismTrendRepository.findTourismTrendByCountryId(countryId);
        if (existingTourismTrend.isPresent()) {
            return existingTourismTrend.get();
        } else {
            TourismTrend newTourismTrend = new TourismTrend();
            newTourismTrend.setCountryId(countryId);
            newTourismTrend.setCountryTourismTrend("[{\"name\":\"Tourismusverlauf\",\"series\":[]},{\"name\":\"Voraussichtlicher Tourismus\",\"series\":[]}]");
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
        return addRest(touristsByCountry, calculateTotalTourists(tourists));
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
        PopularCountries popularCountries = new PopularCountries();
        popularCountries.setTime(LocalDateTime.now());
        popularCountries.setTouristsByCountry(objectMapper.writeValueAsString(touristsByCountry));
        popularCountriesRepository.save(popularCountries);
    }

    private int calculateAverageTourists(ArrayNode seriesArray) {
        int totalTourists = 0;
        int daysToConsider = Math.min(seriesArray.size(), 30);

        for (int i = seriesArray.size() - 1; i >= seriesArray.size() - daysToConsider; i--) {
            JsonNode entry = seriesArray.get(i);
            int tourists = entry.get("value").asInt();
            totalTourists += tourists;
        }

        return totalTourists / daysToConsider;
    }

    private void addTourismPrediction(TourismTrend tourismTrend) throws JsonProcessingException {
        clearTourismPrediction(tourismTrend);
        JsonNode rootNode = objectMapper.readTree(tourismTrend.getCountryTourismTrend());
        ArrayNode seriesArray = (ArrayNode) rootNode.get(1).get("series");
        ArrayNode alternateSeriesArray = (ArrayNode) rootNode.get(0).get("series");
        int totalTourists = 0;
        LocalDate date = LocalDate.now();
        int averageTouristsPerDay = calculateAverageTourists((ArrayNode) rootNode.get(0).get("series"));
        int daysUntil100Tourists = getDaysUntil100Tourists(alternateSeriesArray.get(alternateSeriesArray.size() - 1).get("value").asInt(), averageTouristsPerDay);

        for (int day = 1; day <= daysUntil100Tourists; day++) {
            int predictedTourists;
            if (!seriesArray.isEmpty()) {
                predictedTourists = averageTouristsPerDay + seriesArray.get(seriesArray.size() - 1).get("value").asInt();
            } else {
                predictedTourists = alternateSeriesArray.get(alternateSeriesArray.size() - 1).get("value").asInt();
            }

            ObjectNode newSeries = objectMapper.createObjectNode();
            newSeries.put("value", predictedTourists);
            newSeries.put("name", date.toString());
            seriesArray.add(newSeries);
            date = date.plusDays(1);
            totalTourists += predictedTourists;
        }

        ObjectNode newSeries = objectMapper.createObjectNode();
        newSeries.put("value", 100);
        newSeries.put("name", date.toString());
        seriesArray.add(newSeries);
        date = date.plusDays(1);

        tourismTrend.setCountryTourismTrend(objectMapper.writeValueAsString(rootNode));
        tourismTrend.setDaysUntil100(seriesArray.size() - 1);
    }



    private int getDaysUntil100Tourists(int touristsToday, int averageTouristsPerDay) {
        if (touristsToday >= 100) {
            return 0;
        }
        int remainingTourists = 100 - touristsToday;
        return(int) Math.ceil((double) remainingTourists / averageTouristsPerDay);
    }

    private void clearTourismPrediction(TourismTrend tourismTrend) throws JsonProcessingException {
        JsonNode rootNode = objectMapper.readTree(tourismTrend.getCountryTourismTrend());
        for (JsonNode node : rootNode) {
            if (node.has("name") && "Voraussichtlicher Tourismus".equals(node.get("name").asText())) {
                ((ObjectNode) node).putArray("series").removeAll();
                break;
            }
        }
        tourismTrend.setCountryTourismTrend(objectMapper.writeValueAsString(rootNode));
    }
}
