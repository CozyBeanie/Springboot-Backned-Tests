package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.service.StatisticsService;
import ch.postfinance.ccyp.testbackend.service.dto.PopularCountriesDTO;
import ch.postfinance.ccyp.testbackend.service.dto.TourismTrendDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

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
    public ResponseEntity<PopularCountriesDTO> getMostPopularCountries() {
        PopularCountriesDTO chartData = statisticsService.getMostPopularCountries();
        return ResponseEntity.ok(chartData);
    }

    @GetMapping("/tourism_trend/{countryId}")
    public ResponseEntity<TourismTrendDTO> getTourismTrendByCountryId(@PathVariable Long countryId) {
        Optional<TourismTrendDTO> tourismTrendOptional = statisticsService.getTourismTrendByCountryId(countryId);
        return tourismTrendOptional.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
