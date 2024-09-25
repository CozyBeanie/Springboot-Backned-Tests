package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.mapper.CountryMapper;
import ch.postfinance.ccyp.testbackend.repository.CountryRepository;
import ch.postfinance.ccyp.testbackend.service.dto.CountryDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.springframework.data.domain.Sort.Order.asc;
import static org.springframework.data.domain.Sort.Order.desc;

@Service
@Slf4j
public class CountryService {
    public static final String EMPTY_TOURISM_TREND = "[{\"name\":\"Tourismusverlauf\",\"series\":[]},{\"name\":\"Voraussichtlicher Tourismus\",\"series\":[]}]";
    public static final String HISTORY_NAME = "name";
    private final CountryRepository countryRepository;
    private final CountryMapper countryMapper;

    private EntityManager entityManager;

    public CountryService(CountryRepository countryRepository, CountryMapper countryMapper) {
        this.countryRepository = countryRepository;
        this.countryMapper = countryMapper;
    }

    @PersistenceContext
    public void setEntityManager(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public List<CountryDTO> findAll() {
        return countryRepository.findAll(Sort.by(asc(HISTORY_NAME), desc("population")))
                .stream().map(countryMapper::toDto).toList();
    }

    public CountryDTO findById(Long id) {
        Optional<Country> optionalCountry = countryRepository.findById(id);
        return countryMapper.toDto(optionalCountry.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No country with id %d found.".formatted(id))));
    }

    public CountryDTO create(CountryDTO articleDTO) {
        Country country = countryMapper.toEntity(articleDTO);
        country.setTourists(0);
        country.setTourismTrend(EMPTY_TOURISM_TREND);
        Country savedCountry = countryRepository.save(country);
        return countryMapper.toDto(savedCountry);
    }

    public CountryDTO update(Long id, CountryDTO countryDTO) {
        Country country = countryRepository.findById(id).orElseThrow();
        country = countryMapper.updateEntity(countryDTO, country);
        return countryMapper.toDto(countryRepository.save(country));
    }

    public void saveCountry(Country country) {
        countryRepository.save(country);
    }

    public void delete(Long id) {
        countryRepository.deleteById(id);
    }

    @Transactional
    public void updateTourists(Long countryId, int tourists) {
        Country country = getCountryByIdWithLock(countryId);
        country.setTourists(tourists);
        countryRepository.save(country);
    }

    @Transactional
    public Country getCountryByIdWithLock(Long id) {
        return entityManager.find(Country.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public List<Country> getAllCountries() {
        return countryRepository.findAll();
    }
}
