package ch.postfinance.ccyp.testbackend.service.dto;

public final class TourismDTOBuilder {
    private TourismDTO tourismDTO;

    private TourismDTOBuilder() {
        tourismDTO = new TourismDTO();
    }

    public static TourismDTOBuilder aTourismDTO() {
        return new TourismDTOBuilder();
    }

    public TourismDTOBuilder withCountryId(Long countryId) {
        tourismDTO.setCountryId(countryId);
        return this;
    }

    public TourismDTOBuilder withTouristsAmount(int touristsAmount) {
        tourismDTO.setTouristsAmount(touristsAmount);
        return this;
    }

    public TourismDTO build() {
        return tourismDTO;
    }
}
