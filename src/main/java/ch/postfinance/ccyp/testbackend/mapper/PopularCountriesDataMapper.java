package ch.postfinance.ccyp.testbackend.mapper;

import ch.postfinance.ccyp.testbackend.domain.PopularCountriesData;
import ch.postfinance.ccyp.testbackend.service.dto.PopularCountriesDataDTO;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
@Component
public interface PopularCountriesDataMapper {
    PopularCountriesDataDTO toDto(PopularCountriesData popularCountriesData);

    PopularCountriesData toEntity(PopularCountriesDataDTO popularCountriesDataDTO);
}
