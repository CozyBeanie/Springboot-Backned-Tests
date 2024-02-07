package ch.postfinance.ccyp.testbackend.domain;

public final class CountryBuilder {
    private Country country;

    private CountryBuilder() {
        country = new Country();
    }

    public static CountryBuilder aCountry() {
        return new CountryBuilder();
    }

    public CountryBuilder withId(Long id) {
        country.setId(id);
        return this;
    }

    public CountryBuilder withName(String name) {
        country.setName(name);
        return this;
    }

    public CountryBuilder withCapital(String capital) {
        country.setCapital(capital);
        return this;
    }

    public CountryBuilder withCurrency(String currency) {
        country.setCurrency(currency);
        return this;
    }

    public CountryBuilder withFlag(String flag) {
        country.setFlag(flag);
        return this;
    }

    public CountryBuilder withTourists(Integer tourists) {
        country.setTourists(tourists);
        return this;
    }

    public CountryBuilder withTourismTrend(String tourismTrend) {
        country.setTourismTrend(tourismTrend);
        return this;
    }

    public CountryBuilder withDaysUntil100Tourists(Integer daysUntil100Tourists) {
        country.setDaysUntil100Tourists(daysUntil100Tourists);
        return this;
    }

    public Country build() {
        return country;
    }
}
