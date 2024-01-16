package ch.postfinance.ccyp.testbackend.mapper;

import ch.postfinance.ccyp.testbackend.domain.ChartData;
import ch.postfinance.ccyp.testbackend.service.dto.ChartDataDTO;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
@Component
public interface ChartDataMapper {
    ChartDataDTO toDto(ChartData chartData);

    ChartData toEntity(ChartDataDTO chartDataDTO);
}
