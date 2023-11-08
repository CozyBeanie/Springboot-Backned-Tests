package ch.postfinance.ccyp.testbackend.mapper;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.service.dto.CountryDTO;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Mapper(componentModel = "spring")
@Component
public interface CountryMapper {
    CountryDTO toDto(Country country);
    Country toEntity(CountryDTO countryDTO);
}
