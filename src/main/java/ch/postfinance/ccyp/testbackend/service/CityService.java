package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.City;
import ch.postfinance.ccyp.testbackend.mapper.CityMapper;
import ch.postfinance.ccyp.testbackend.repository.CityRepository;
import ch.postfinance.ccyp.testbackend.service.dto.CityDTO;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@AllArgsConstructor
public class CityService {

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

    public List<CityDTO> saveOrUpdateAllCities(List<CityDTO> cities) {
        List<City> collect = cities.stream().map(cityMapper::toEntity).toList();

        List<City> saved = cityRepository.saveAll(collect);

        return saved.stream().map(cityMapper::toDto).toList();
    }
}
