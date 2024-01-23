package ch.postfinance.ccyp.testbackend.mapper;

import ch.postfinance.ccyp.testbackend.domain.Tourism;
import ch.postfinance.ccyp.testbackend.service.dto.TourismDTO;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
@Component
public interface TourismMapper {
    TourismDTO toDto(Tourism tourism);

    Tourism toEntity(TourismDTO tourismDTO);
}
