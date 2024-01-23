package ch.postfinance.ccyp.testbackend.mapper;

import ch.postfinance.ccyp.testbackend.domain.TourismTrend;
import ch.postfinance.ccyp.testbackend.service.dto.TourismTrendDTO;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
@Component
public interface TourismTrendMapper {
    TourismTrendDTO toDto(TourismTrend tourismTrend);
    TourismTrend toEntity(TourismTrendDTO tourismTrendDTO);
}
