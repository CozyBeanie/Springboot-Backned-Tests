package ch.postfinance.ccyp.testbackend.mapper;

import ch.postfinance.ccyp.testbackend.domain.TouristGroup;
import ch.postfinance.ccyp.testbackend.service.dto.TouristGroupDTO;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
@Component
public interface TouristGroupMapper {
    TouristGroupDTO toDto(TouristGroup touristGroup);

    TouristGroup toEntity(TouristGroupDTO touristGroupDTO);
}
