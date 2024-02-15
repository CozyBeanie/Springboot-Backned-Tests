package ch.postfinance.ccyp.testbackend.domain;

import java.time.LocalDateTime;

public final class TourismBuilder {
    private Tourism tourism;

    private TourismBuilder() {
        tourism = new Tourism();
    }

    public static TourismBuilder aTourism() {
        return new TourismBuilder();
    }

    public TourismBuilder withId(Long id) {
        tourism.setId(id);
        return this;
    }

    public TourismBuilder withCountryId(Long countryId) {
        tourism.setCountryId(countryId);
        return this;
    }

    public TourismBuilder withTime(LocalDateTime time) {
        tourism.setTime(time);
        return this;
    }

    public TourismBuilder withTouristsAmount(int touristsAmount) {
        tourism.setTouristsAmount(touristsAmount);
        return this;
    }

    public Tourism build() {
        return tourism;
    }
}
