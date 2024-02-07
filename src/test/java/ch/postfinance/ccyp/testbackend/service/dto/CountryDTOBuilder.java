package ch.postfinance.ccyp.testbackend.service.dto;

public final class CountryDTOBuilder {
    private CountryDTO countryDTO;

    private CountryDTOBuilder() {
        countryDTO = new CountryDTO();
    }

    public static CountryDTOBuilder aCountryDTO() {
        return new CountryDTOBuilder();
    }

    public CountryDTOBuilder withId(Long id) {
        countryDTO.setId(id);
        return this;
    }

    public CountryDTOBuilder withName(String name) {
        countryDTO.setName(name);
        return this;
    }

    public CountryDTOBuilder withCapital(String capital) {
        countryDTO.setCapital(capital);
        return this;
    }

    public CountryDTOBuilder withCurrency(String currency) {
        countryDTO.setCurrency(currency);
        return this;
    }

    public CountryDTOBuilder withFlag(String flag) {
        countryDTO.setFlag(flag);
        return this;
    }

    public CountryDTOBuilder withTourismTrend(String tourismTrend) {
        countryDTO.setTourismTrend(tourismTrend);
        return this;
    }

    public CountryDTOBuilder withDaysUntil100Tourists(Integer daysUntil100Tourists) {
        countryDTO.setDaysUntil100Tourists(daysUntil100Tourists);
        return this;
    }

    public CountryDTO build() {
        return countryDTO;
    }
}
