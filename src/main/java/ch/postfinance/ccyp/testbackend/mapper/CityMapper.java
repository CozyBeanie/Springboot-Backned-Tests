package ch.postfinance.ccyp.testbackend.mapper;

import ch.postfinance.ccyp.testbackend.domain.City;
import ch.postfinance.ccyp.testbackend.service.dto.CityDTO;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
@Component
public interface CityMapper {

    CityDTO toDto(City city);
    City toEntity(CityDTO cityDTO);
}
