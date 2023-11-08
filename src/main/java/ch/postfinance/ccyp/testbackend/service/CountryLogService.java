package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.CountryLog;
import ch.postfinance.ccyp.testbackend.mapper.CountryLogMapper;
import ch.postfinance.ccyp.testbackend.repository.CountryLogRepository;
import ch.postfinance.ccyp.testbackend.service.dto.CountryLogDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CountryLogService {

    private final CountryLogRepository logRepository;
    private final CountryLogMapper logMapper;

    public CountryLogService(CountryLogRepository logRepository, CountryLogMapper logMapper) {
        this.logRepository = logRepository;
        this.logMapper = logMapper;
    }

    public List<CountryLogDTO> findAll() {
        return logRepository.findAll().stream().map(logMapper::toDto).collect(Collectors.toList());
    }

    public List<CountryLogDTO> findAllByCountryId(Long countryId) {
        return logRepository.findAllByCountryId(countryId).stream().map(logMapper::toDto).collect(Collectors.toList());
    }

    public CountryLogDTO create(CountryLogDTO logDTO) {
        CountryLog log = logMapper.toEntity(logDTO);
        CountryLog savedLog = logRepository.save(log);
        return logMapper.toDto(savedLog);
    }
}
