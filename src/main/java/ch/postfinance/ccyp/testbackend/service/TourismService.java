package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.Tourism;
import ch.postfinance.ccyp.testbackend.mapper.TourismMapper;
import ch.postfinance.ccyp.testbackend.repository.TourismRepository;
import ch.postfinance.ccyp.testbackend.service.dto.TourismDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class TourismService {
    private final TourismRepository tourismRepository;
    private final TourismMapper tourismMapper;
    private final CountryService countryService;



    @Autowired
    public TourismService(TourismRepository tourismRepository, TourismMapper tourismMapper, CountryService countryService) {
        this.tourismRepository = tourismRepository;
        this.tourismMapper = tourismMapper;
        this.countryService = countryService;
    }

    public List<TourismDTO> visitCountries(List<TourismDTO> tourists) {
        List<TourismDTO> touristGroups = new ArrayList<>();
        for (TourismDTO tourismDTO : tourists) {
            Tourism tourism = tourismMapper.toEntity(tourismDTO);
            tourism.setTime(LocalDateTime.now());
            tourismRepository.save(tourism);
            updateCountryTourists(tourismDTO.getCountryId(), tourismDTO.getTouristsAmount());
            touristGroups.add(tourismDTO);
        }
        return touristGroups;
    }

    public List<Tourism> findByTimeAfter(LocalDateTime time) {
        return tourismRepository.findByTimeAfter(time);
    }

    private void updateCountryTourists(Long countryId, int tourists) {
        Country country = countryService.getCountryByIdWithLock(countryId);

        int existingTouristAmount = country.getTourists() == null ? 0 : country.getTourists();
        int newTouristAmount = existingTouristAmount + tourists;
        countryService.updateTourists(countryId, newTouristAmount);
    }
}
