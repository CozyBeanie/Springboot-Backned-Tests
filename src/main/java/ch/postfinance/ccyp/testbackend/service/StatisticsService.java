package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.ChartData;
import ch.postfinance.ccyp.testbackend.domain.TouristGroup;
import ch.postfinance.ccyp.testbackend.mapper.ChartDataMapper;
import ch.postfinance.ccyp.testbackend.repository.ChartDataRepository;
import ch.postfinance.ccyp.testbackend.service.dto.ChartDataDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class StatisticsService {
    private final TouristGroupService touristGroupService;
    private final ChartDataRepository chartDataRepository;
    private final CountryService countryService;
    private final ObjectMapper objectMapper;
    private final ChartDataMapper chartDataMapper;

    @Autowired
    public StatisticsService(TouristGroupService touristGroupService, ChartDataRepository chartDataRepository, CountryService countryService, ObjectMapper objectMapper, ChartDataMapper chartDataMapper) {
        this.touristGroupService = touristGroupService;
        this.chartDataRepository = chartDataRepository;
        this.countryService = countryService;
        this.objectMapper = objectMapper;
        this.chartDataMapper = chartDataMapper;
    }

    @Scheduled(cron="0 29 16 * * 1-5")
    public void prepareMostPopularCountries() throws JsonProcessingException {
        LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);
        List<TouristGroup> touristsLastMonth = touristGroupService.findByTimeAfter(lastMonth);
        Map<String, Double> tourismPercentage = calculateTourismPercentage(touristsLastMonth);
        List<Map<String, Object>> chartDataList = new ArrayList<>();
        for(Map.Entry<String, Double> entry : tourismPercentage.entrySet()) {
            Map<String, Object> chartData = new HashMap<>();
            chartData.put("name", entry.getKey());
            chartData.put("value", entry.getValue());
            chartDataList.add(chartData);
        }
        ChartData chartData = new ChartData();
        chartData.setName("Most Popular Countries");
        chartData.setData(objectMapper.writeValueAsString(chartDataList));
        chartData.setTime(LocalDateTime.now());
        chartDataRepository.save(chartData);
    }

    public ChartDataDTO getMostPopularCountries() {
        ChartData chartData = chartDataRepository.findFirstByNameOrderByTimeDesc("Most Popular Countries");
        return chartDataMapper.toDto(chartData);
    }

    private Map<String, Double> calculateTourismPercentage(List<TouristGroup> tourists) {
        Map<String, Integer> touristCount = new HashMap<>();
        for (TouristGroup tourist : tourists) {
            touristCount.merge(countryService.getCountryByIdWithLock(tourist.getCountryId()).getName(), tourist.getGroupSize(), Integer::sum);
        }
        double totalTourists = touristCount.values().stream().mapToDouble(Integer::doubleValue).sum();
        Map<String, Double> tourismPercentage = new HashMap<>();
        for(Map.Entry<String, Integer> entry : touristCount.entrySet()) {
            double percentage = Math.round(((entry.getValue() / totalTourists) * 100) * 100.0) / 100.0;
            tourismPercentage.put(entry.getKey(), percentage);
        }
        return tourismPercentage;
    }


}
