package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.mapper.CountryMapper;
import ch.postfinance.ccyp.testbackend.repository.CountryRepository;
import ch.postfinance.ccyp.testbackend.service.dto.CountryDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CountryService {
    private final CountryRepository countryRepository;
    private final CountryMapper countryMapper;

    public CountryService(CountryRepository countryRepository, CountryMapper countryMapper) {
        this.countryRepository = countryRepository;
        this.countryMapper = countryMapper;
    }

    public List<CountryDTO> findAll() {
        return countryRepository.findAll().stream().map(countryMapper::toDto).collect(Collectors.toList());
    }

    public CountryDTO findById(Long id) {
        Country country = countryRepository.findById(id).orElseThrow();
        return countryMapper.toDto(country);
    }

    public CountryDTO create(CountryDTO articleDTO) {
        Country country = countryMapper.toEntity(articleDTO);
        Country savedCountry = countryRepository.save(country);
        return countryMapper.toDto(savedCountry);
    }

    public CountryDTO update(Long id, CountryDTO countryDTO) {
        Country country = countryRepository.findById(id).orElseThrow();
        country.setName(countryDTO.getName());
        country.setCapital(countryDTO.getCapital());
        country.setCurrency(countryDTO.getCurrency());
        country.setFlag(countryDTO.getFlag());

        return countryMapper.toDto(countryRepository.save(country));
    }
    public void delete(Long id) {
        countryRepository.deleteById(id);
    }
}
