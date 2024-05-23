package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.SingleSeries;
import ch.postfinance.ccyp.testbackend.domain.MultiSeries;
import ch.postfinance.ccyp.testbackend.domain.Tourism;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class PredictionService {
    private final TourismService tourismService;
    private final JsonProcessingService jsonProcessingService;


    public PredictionService(TourismService tourismService, JsonProcessingService jsonProcessingService) {
        this.tourismService = tourismService;
        this.jsonProcessingService = jsonProcessingService;
    }

    public void updateTourismPrediction(Country country) {
        clearTourismPrediction(country);
        MultiSeries[] tourismTrend = jsonProcessingService.deserializeMultiSeries(country.getTourismTrend());
        List<SingleSeries> tourismPrediction = tourismTrend[1].getSeries();

        LocalDate date = LocalDate.now();
        int averageTourists = calculateAverageTourists(country);
        if (averageTourists == 0) {
            return;
        }
        int daysUntilNoMoreTourists = daysUntilNoMoreTourists(country, averageTourists);

        for (int days = 1; days <= daysUntilNoMoreTourists; days++) {
            int predictedTourists = calculatePredictedTourists(averageTourists, tourismPrediction, country);
            addTourismPredictionEntry(tourismPrediction, date, predictedTourists);
            date = date.plusDays(1);
        }

        addTourismPredictionEntry(tourismPrediction, date, 0);
        country.setTourismTrend(jsonProcessingService.serialize(tourismTrend));
        country.setDaysUntil100Tourists(daysUntilNoMoreTourists);
    }

    private void clearTourismPrediction(Country country) {
        MultiSeries[] tourismTrend = jsonProcessingService.deserializeMultiSeries(country.getTourismTrend());
        tourismTrend[1].getSeries().clear();
        String updatedTourismTrend = jsonProcessingService.serialize(tourismTrend);
        country.setTourismTrend(updatedTourismTrend);
    }

    private int daysUntilNoMoreTourists(Country country, int averageTourists) {
        return country.getTourists() / averageTourists;
    }

    private void addTourismPredictionEntry(List<SingleSeries> tourismPrediction, LocalDate date, int predictedTourists) {
        tourismPrediction.add(new SingleSeries(date.toString(), predictedTourists));
    }

    private int calculatePredictedTourists(int averageTouristsPerDay, List<SingleSeries> tourismPrediction, Country country) {
        if (!tourismPrediction.isEmpty()) {
            return tourismPrediction.get(tourismPrediction.size() - 1).getValue() - averageTouristsPerDay;
        }
        return country.getTourists();
    }

    private int calculateAverageTourists(Country country) {
        List<Tourism> tourismList = tourismService.findByTimeAfter(LocalDateTime.now().minusMonths(1));
        int totalTourists = tourismList.stream()
                .filter(tourism -> tourism.getCountryId().equals(country.getId()))
                .mapToInt(Tourism::getTouristsAmount)
                .sum();

        return (int) Math.ceil((double) totalTourists / calculateWeekdaysLastMonth());
    }

    private int calculateWeekdaysLastMonth() {
        LocalDate today = LocalDate.now().minusMonths(1).withDayOfMonth(1);
        LocalDate aMonthAgo = LocalDate.now().minusMonths(1).withDayOfMonth(LocalDate.now().minusMonths(1).lengthOfMonth());
        DayOfWeek weekdayToday = today.getDayOfWeek();
        DayOfWeek weekdayAMonthAgo = aMonthAgo.getDayOfWeek();
        long days = ChronoUnit.DAYS.between(today, aMonthAgo);
        long daysWithoutWeekends = days - 2 * ((days + weekdayToday.getValue()) / 7);
        return (int) (daysWithoutWeekends + (weekdayToday == DayOfWeek.SUNDAY ? 1 : 0) + (weekdayAMonthAgo == DayOfWeek.SUNDAY ? 1 : 0));
    }
}
