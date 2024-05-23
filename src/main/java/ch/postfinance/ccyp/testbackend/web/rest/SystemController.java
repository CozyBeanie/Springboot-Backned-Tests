package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.service.PopularCountriesService;
import ch.postfinance.ccyp.testbackend.service.TourismTrendService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@RequestMapping("/api/system")
@AllArgsConstructor
public class SystemController {

    private PopularCountriesService popularCountriesService;
    private TourismTrendService tourismTrendService;

    @PutMapping("/update")
    public void updateStatistics() {
        popularCountriesService.prepareMostPopularCountries();
        tourismTrendService.updateCountryTourismTrends();
    }
}
