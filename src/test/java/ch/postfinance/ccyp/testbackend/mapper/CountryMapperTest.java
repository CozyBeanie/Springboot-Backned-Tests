package ch.postfinance.ccyp.testbackend.mapper;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.CountryBuilder;
import ch.postfinance.ccyp.testbackend.service.dto.CountryDTOBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
class CountryMapperTest {

    private CountryMapper countryMapper = Mappers.getMapper(CountryMapper.class);

    @Test
    void mappingFromCountryToDtoShouldSucceed() {
        // arrange
        var country = CountryBuilder.aCountry()
                .withName("Sweden")
                .withId(42L)
                .withCapital("Stockholm")
                .withCurrency("SEK")
                .build();

        // act
        var dto = countryMapper.toDto(country);

        // assert
        assertEquals(country.getName(), dto.getName());
        assertEquals(country.getId(), dto.getId());
        assertEquals(country.getCapital(), dto.getCapital());
        assertEquals(country.getCurrency(), dto.getCurrency());
    }

    @Test
    void mappingFromCountryDtoToModelShouldSucceed() {
        // arrange
        var dto = CountryDTOBuilder.aCountryDTO()
                .withName("Sweden")
                .withId(42L)
                .withCapital("Stockholm")
                .withCurrency("SEK")
                .build();

        // act
        var entity = countryMapper.toEntity(dto);

        // assert
        assertEquals(dto.getName(), entity.getName());
        assertEquals(dto.getId(), entity.getId());
        assertEquals(dto.getCapital(), entity.getCapital());
        assertEquals(dto.getCurrency(), entity.getCurrency());
        assertNull(entity.getTourists());
    }

}