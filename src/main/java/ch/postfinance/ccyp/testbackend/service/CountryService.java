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
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CountryService {
    private static final String EMPTY_TOURISM_TREND = "[{\"name\":\"Tourismusverlauf\",\"series\":[]},{\"name\":\"Voraussichtlicher Tourismus\",\"series\":[]}]";
    private final CountryRepository countryRepository;
    private final CountryMapper countryMapper;
    @PersistenceContext
    private EntityManager entityManager;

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
        country.setTourists(0);
        country.setTourismTrend(EMPTY_TOURISM_TREND);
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
