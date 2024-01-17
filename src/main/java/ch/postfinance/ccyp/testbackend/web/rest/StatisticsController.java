package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.service.StatisticsService;
import ch.postfinance.ccyp.testbackend.service.dto.PopularCountriesDataDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
