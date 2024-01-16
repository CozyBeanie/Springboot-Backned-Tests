package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.TouristGroup;
import ch.postfinance.ccyp.testbackend.mapper.TouristGroupMapper;
import ch.postfinance.ccyp.testbackend.repository.TouristGroupRepository;
import ch.postfinance.ccyp.testbackend.service.dto.TouristGroupDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class TouristGroupService {
    private final TouristGroupRepository touristGroupRepository;
    private final TouristGroupMapper touristGroupMapper;
    private final CountryService countryService;

    @Autowired
    public TouristGroupService(TouristGroupRepository touristGroupRepository, TouristGroupMapper touristGroupMapper, CountryService countryService) {
        this.touristGroupRepository = touristGroupRepository;
        this.touristGroupMapper = touristGroupMapper;
        this.countryService = countryService;
    }

    public List<TouristGroupDTO> visitCountries(List<TouristGroupDTO> tourists) {
        List<TouristGroupDTO> touristGroups = new ArrayList<>();
        for (TouristGroupDTO touristGroupDTO : tourists) {
            TouristGroup touristGroup = touristGroupMapper.toEntity(touristGroupDTO);
            touristGroup.setTime(LocalDateTime.now());
            touristGroupRepository.save(touristGroup);
            updateCountryTourists(touristGroupDTO.getCountryId(), touristGroupDTO.getGroupSize());
            touristGroups.add(touristGroupDTO);
        }
        return touristGroups;
    }

    public List<TouristGroup> findByTimeAfter(LocalDateTime time) {
        return touristGroupRepository.findByTimeAfter(time);
    }

    private void updateCountryTourists(Long countryId, int tourists) {
        Country country = countryService.getCountryByIdWithLock(countryId);
        int newTouristAmount = country.getTourists() + tourists;
        countryService.updateTourists(countryId, newTouristAmount);
    }
}
