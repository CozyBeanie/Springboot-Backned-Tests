package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.service.PopularCountriesService;
import ch.postfinance.ccyp.testbackend.service.dto.PopularCountriesDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/api/popular_countries")
public class PopularCountriesController {
    private final PopularCountriesService popularCountriesService;

    @Autowired
    public PopularCountriesController(PopularCountriesService popularCountriesService) {
        this.popularCountriesService = popularCountriesService;
    }

    @GetMapping("/most_popular")
    public ResponseEntity<PopularCountriesDTO> getMostPopularCountries() {
        PopularCountriesDTO popularCountries = popularCountriesService.getMostPopularCountries();
        return ResponseEntity.ok(popularCountries);
    }
}
