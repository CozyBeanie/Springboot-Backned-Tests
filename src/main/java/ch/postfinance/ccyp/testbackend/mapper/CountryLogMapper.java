package ch.postfinance.ccyp.testbackend.mapper;

import ch.postfinance.ccyp.testbackend.domain.CountryLog;
import ch.postfinance.ccyp.testbackend.service.dto.CountryLogDTO;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Mapper(componentModel = "spring")
@Component
public interface CountryLogMapper {

    CountryLogDTO toDto(CountryLog log);

    CountryLog toEntity(CountryLogDTO logDTO);
}
