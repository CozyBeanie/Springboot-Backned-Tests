package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.service.StatisticsService;
import ch.postfinance.ccyp.testbackend.service.dto.PopularCountriesDataDTO;
import ch.postfinance.ccyp.testbackend.service.dto.TourismHistoryDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/api/statistics")
public class StatisticsController {
    private final StatisticsService statisticsService;

    @Autowired
    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/most_popular")
    public ResponseEntity<PopularCountriesDataDTO> getMostPopularCountries() {
        PopularCountriesDataDTO chartData = statisticsService.getMostPopularCountries();
        return ResponseEntity.ok(chartData);
    }

    @GetMapping("/tourism_history/{id}")
    public ResponseEntity<TourismHistoryDTO> getTourismHistoryById(@PathVariable Long id) throws JsonProcessingException {
        TourismHistoryDTO tourismHistory = statisticsService.getTourismHistoryById(id);
        return ResponseEntity.ok(tourismHistory);
    }
}
