package ch.postfinance.ccyp.testbackend.mapper;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.service.dto.CountryDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring", uses = CityMapper.class)
@Component
public interface CountryMapper {
    CountryDTO toDto(Country country);
    Country toEntity(CountryDTO countryDTO);

    @Mapping(target = "id", ignore = true)
    Country updateEntity(CountryDTO countryDTO, @MappingTarget Country target);
}
