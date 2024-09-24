package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.CountryBuilder;
import ch.postfinance.ccyp.testbackend.repository.CountryRepository;
import ch.postfinance.ccyp.testbackend.service.dto.CityDTO;
import ch.postfinance.ccyp.testbackend.service.dto.CityDTOBuilder;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase;
import org.flywaydb.test.annotation.FlywayTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureEmbeddedDatabase
@FlywayTest
class CityControllerIT {

    @SpyBean
    private CountryRepository countryRepository;

    @Autowired
    private TestRestTemplate restTemplate;


    @Test
    void createCityOnCountrySucceeds() {
        // arrange
        Country sweden = CountryBuilder.aCountry().withId(1L).withName("Sweden").build();
        countryRepository.save(sweden);

        List<CityDTO> cities = List.of(CityDTOBuilder.aCityDTO().withName("Eskilstuna").withCountryCode("SE").withGeonameId(63224L).build());

        // act
        HttpEntity<List<CityDTO>> httpEntity = new HttpEntity<>(cities);
        ResponseEntity<List<CityDTO>> response = restTemplate.exchange("/api/city/country/{countryId}", HttpMethod.POST, httpEntity,
                new ParameterizedTypeReference<List<CityDTO>>() {
                }, sweden.getId());

        // assert
        verify(countryRepository).save(sweden);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(cities);
    }
}
