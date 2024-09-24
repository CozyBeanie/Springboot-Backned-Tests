package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.CountryBuilder;
import ch.postfinance.ccyp.testbackend.mapper.CityMapper;
import ch.postfinance.ccyp.testbackend.repository.CityRepository;
import ch.postfinance.ccyp.testbackend.repository.CountryRepository;
import ch.postfinance.ccyp.testbackend.service.dto.CityDTO;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase;
import org.flywaydb.test.annotation.FlywayTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;

@SpringBootTest
@AutoConfigureEmbeddedDatabase
@FlywayTest
class CityServiceIT {

    public static final String COUNTRY_CODE = "FOO";
    @SpyBean
    private CountryRepository countryRepository;

    @SpyBean
    private CityRepository cityRepository;

    @SpyBean
    private CityMapper cityMapper;

    @Autowired
    private CityService cityService;

    private Country country;
    private CityDTO cityDTO;

    @Test
    void testSavingACityForACountrySucceeds() {
        // arrange
        createFooland();
        createFooCity();

        // act
        cityService.saveOrUpdateAllCities(country.getId(), cityList());

        // assert
        verify(cityRepository).saveAll(anyList());
        List<CityDTO> foolandCities = cityService.findAllByCountryCode(COUNTRY_CODE);
        assertThat(foolandCities).hasSize(1);
        assertThat(foolandCities.getFirst()).isEqualTo(cityDTO);
    }

    private void createFooCity() {
        cityDTO = new CityDTO();
        cityDTO.setName("Foo City");
        cityDTO.setCountryCode(COUNTRY_CODE);
        cityDTO.setGeonameId(42L);
    }

    private List<CityDTO> cityList() {
        return List.of(cityDTO);
    }

    private void createFooland() {
        country = countryRepository.save(countryRepository.save(CountryBuilder.aCountry().withName("Fooland").withCapital("Bar").withCurrency("Foolars").build()));
    }

}