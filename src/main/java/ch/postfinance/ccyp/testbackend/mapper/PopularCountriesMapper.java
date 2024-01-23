package ch.postfinance.ccyp.testbackend.mapper;

import ch.postfinance.ccyp.testbackend.domain.PopularCountries;
import ch.postfinance.ccyp.testbackend.service.dto.PopularCountriesDTO;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
@Component
public interface PopularCountriesMapper {
    PopularCountriesDTO toDto(PopularCountries popularCountries);

    PopularCountries toEntity(PopularCountriesDTO popularCountriesDTO);
}
