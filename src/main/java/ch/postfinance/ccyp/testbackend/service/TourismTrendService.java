package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.MultiSeries;
import ch.postfinance.ccyp.testbackend.domain.SingleSeries;

import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;


@Service
public class TourismTrendService {
    private final PredictionService predictionService;
    private final CountryService countryService;
    private final JsonProcessingService jsonProcessingService;


    public TourismTrendService(PredictionService predictionService, CountryService countryService, JsonProcessingService jsonProcessingService) {
        this.predictionService = predictionService;
        this.countryService = countryService;
        this.jsonProcessingService = jsonProcessingService;
    }

    @Scheduled(cron = "0 19 13 * * 1-5")
    public void updateCountryTourismTrends() {
        List<Country> allCountries = countryService.getAllCountries();
        for (Country country : allCountries) {
            updateTourismTrend(country);
            countryService.saveCountry(country);
        }
    }

    @Scheduled(cron = "0 55 12 * * *")
    public void clearCountryTourismHistory() {
        List<Country> allCountries = countryService.getAllCountries();
        for (Country country : allCountries) {
            MultiSeries[] tourismTrend = jsonProcessingService.deserializeMultiSeries(country.getTourismTrend());
            tourismTrend[0].getSeries().clear();
            String updatedTourismTrend = jsonProcessingService.serialize(tourismTrend);
            country.setTourismTrend(updatedTourismTrend);
            countryService.saveCountry(country);
        }
    }

    public void updateTourismTrend(Country country) {
        String trendJson = StringUtils.defaultIfBlank(country.getTourismTrend(), CountryService.EMPTY_TOURISM_TREND);
        MultiSeries[] tourismTrend = jsonProcessingService.deserializeMultiSeries(trendJson);
        List<SingleSeries> tourismHistory = tourismTrend[0].getSeries();
        SingleSeries entry = new SingleSeries(LocalDate.now().toString(), country.getTourists());
        tourismHistory.add(entry);
        country.setTourismTrend(jsonProcessingService.serialize(tourismTrend));

        if (country.getTourists() != null && country.getTourists() != 0) {
            predictionService.updateTourismPrediction(country);
        }
    }
}
