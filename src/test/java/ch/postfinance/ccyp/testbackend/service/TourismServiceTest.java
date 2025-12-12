package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Tourism;
import ch.postfinance.ccyp.testbackend.mapper.TourismMapper;
import ch.postfinance.ccyp.testbackend.repository.TourismRepository;
import ch.postfinance.ccyp.testbackend.service.dto.TourismDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.List;

import static ch.postfinance.ccyp.testbackend.domain.CountryBuilder.*;
import static ch.postfinance.ccyp.testbackend.domain.TourismBuilder.*;
import static ch.postfinance.ccyp.testbackend.service.dto.TourismDTOBuilder.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.BDDMockito.*;

@ExtendWith(SpringExtension.class)
class TourismServiceTest {


    @Mock
    private TourismRepository tourismRepository;

    @Mock
    private CountryService countryService;

    @Spy
    private TourismMapper tourismMapper = Mappers.getMapper(TourismMapper.class);

    @InjectMocks
    private TourismService tourismService;

    // "normales" Mockito
    @Test
    void findByTimeAfterReturnsEntriesAfterGivenTime() {
        //Arrange
        var time = LocalDateTime.of(2020, 1, 1, 0, 0);

        var tourism = aTourism()
                .withTime(LocalDateTime.of(2021, 1, 1, 0, 0))
                .build();

        when(tourismRepository.findByTimeAfter(any(LocalDateTime.class))).thenReturn(List.of(tourism));

        //Act
        List<Tourism> tourismList = tourismService.findByTimeAfter(time);

        //Assert
        verify(tourismRepository).findByTimeAfter(time);
        assertThat(tourismList)
                .hasSize(1);
        assertThat(tourismList.getFirst().getTime())
                .isAfter(time)
                .isAfterOrEqualTo(time);
    }

}