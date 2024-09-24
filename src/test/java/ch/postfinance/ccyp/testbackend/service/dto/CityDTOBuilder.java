package ch.postfinance.ccyp.testbackend.service.dto;

public final class CityDTOBuilder {
    private CityDTO cityDTO;

    private CityDTOBuilder() {
        cityDTO = new CityDTO();
    }

    public static CityDTOBuilder aCityDTO() {
        return new CityDTOBuilder();
    }

    public CityDTOBuilder withGeonameId(Long geonameId) {
        cityDTO.setGeonameId(geonameId);
        return this;
    }

    public CityDTOBuilder withName(String name) {
        cityDTO.setName(name);
        return this;
    }

    public CityDTOBuilder withCountryCode(String countryCode) {
        cityDTO.setCountryCode(countryCode);
        return this;
    }

    public CityDTOBuilder withLatitude(String latitude) {
        cityDTO.setLatitude(latitude);
        return this;
    }

    public CityDTOBuilder withLongitude(String longitude) {
        cityDTO.setLongitude(longitude);
        return this;
    }

    public CityDTO build() {
        return cityDTO;
    }
}
