package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.City;
import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.mapper.CityMapper;
import ch.postfinance.ccyp.testbackend.repository.CityRepository;
import ch.postfinance.ccyp.testbackend.repository.CountryRepository;
import ch.postfinance.ccyp.testbackend.service.dto.CityDTO;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

@Service
@AllArgsConstructor
@SuppressWarnings("java:S6204")
public class CityService {

    private CountryRepository countryRepository;
    private CityRepository cityRepository;
    private CityMapper cityMapper;

    public CityDTO getByGeonameId(Long geonameId) {
        return cityRepository.findById(geonameId)
                .map(cityMapper::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<CityDTO> findAllByCountryCode(String countryCode) {
        List<City> cities = cityRepository.findByCountryCodeOrderByNameAsc(countryCode);
        return cities.stream().map(cityMapper::toDto).toList();
    }

    public List<CityDTO> saveOrUpdateAllCities(Long countryId, List<CityDTO> cityDTOs) {
        Country country = countryRepository.findById(countryId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        List<City> existingCities = country.getCities();

        List<City> cityList = cityDTOs.stream()
                .map(cityMapper::toEntity)
                .collect(toList());

        List<City> toSave = Stream.concat(existingCities.stream(), cityList.stream())
                .distinct().collect(toList());

        toSave.forEach(city -> city.setCountry(country));
        country.setCities(toSave);

        List<City> saved = cityRepository.saveAll(toSave);
//        countryRepository.save(country);

        return saved.stream().map(cityMapper::toDto).toList();
    }
}
