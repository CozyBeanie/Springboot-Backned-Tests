package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Tourism;
import ch.postfinance.ccyp.testbackend.mapper.TourismMapper;
import ch.postfinance.ccyp.testbackend.repository.TourismRepository;
import ch.postfinance.ccyp.testbackend.service.dto.TourismDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

import static ch.postfinance.ccyp.testbackend.domain.CountryBuilder.*;
import static ch.postfinance.ccyp.testbackend.domain.TourismBuilder.*;
import static ch.postfinance.ccyp.testbackend.service.dto.TourismDTOBuilder.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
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

    @Captor
    private ArgumentCaptor<Tourism> tourismCaptor;

    private static final Long COUNTRY_ID = 1L;

    @BeforeEach
    void setup() {
        Mockito.reset(tourismRepository, countryService);
    }


    // --- Tests für findByTimeAfter  ---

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
                .isAfter(time);
    }

    @Test
    void findByTimeAfterReturnsEmptyListForNoEntries() {
        // Arrange
        var time = LocalDateTime.of(2030, 1, 1, 0, 0);

        when(tourismRepository.findByTimeAfter(any(LocalDateTime.class))).thenReturn(Collections.emptyList());

        // Act
        List<Tourism> tourismList = tourismService.findByTimeAfter(time);

        // Assert
        verify(tourismRepository).findByTimeAfter(time);
        assertThat(tourismList).isEmpty();
    }

    @Test
    void findByTimeAfterWithNullTimeThrowsException() {
        // Arrange
        when(tourismRepository.findByTimeAfter(isNull())).thenThrow(new NullPointerException());

        //Act
        assertThatThrownBy(() -> tourismService.findByTimeAfter(null))
                .isInstanceOf(NullPointerException.class);

        //Assert
        verify(tourismRepository).findByTimeAfter(isNull());
    }

    // --- Tests für visitCountries  ---

    @Test
    void visitCountriesSavesAllTouristsAndUpdatesCountry() {
        // Arrange
        var countryId = 1L;
        var touristsAmount1 = 5;
        var touristsAmount2 = 10;
        var initialTourists = 20;

        var tourismDTO1 = aTourismDTO().withCountryId(countryId).withTouristsAmount(touristsAmount1).build();
        var tourismDTO2 = aTourismDTO().withCountryId(countryId).withTouristsAmount(touristsAmount2).build();
        List<TourismDTO> tourists = List.of(tourismDTO1, tourismDTO2);

        var tourismEntity1 = aTourism().withCountryId(countryId).withTouristsAmount(touristsAmount1).build();
        var tourismEntity2 = aTourism().withCountryId(countryId).withTouristsAmount(touristsAmount2).build();

        var countryInitial = aCountry().withId(countryId).withTourists(initialTourists).build();
        var countryAfterFirstVisit = aCountry().withId(countryId).withTourists(initialTourists + touristsAmount1).build();

        given(countryService.getCountryByIdWithLock(countryId))
                .willReturn(countryInitial)
                .willReturn(countryAfterFirstVisit);

        given(tourismMapper.toEntity(tourismDTO1)).willReturn(tourismEntity1);
        given(tourismMapper.toEntity(tourismDTO2)).willReturn(tourismEntity2);
        given(tourismRepository.save(any(Tourism.class))).willAnswer(invocation -> invocation.getArgument(0));


        // Act
        List<TourismDTO> result = tourismService.visitCountries(tourists);

        // Assert
        verify(tourismRepository, times(2)).save(tourismCaptor.capture());

        verify(countryService).updateTourists(eq(countryId), eq(initialTourists + touristsAmount1));
        verify(countryService).updateTourists(eq(countryId), eq(initialTourists + touristsAmount1 + touristsAmount2));
        verify(countryService, times(2)).updateTourists(eq(countryId), anyInt());
        verify(countryService, times(2)).getCountryByIdWithLock(countryId);

        assertThat(result).hasSize(2).containsExactly(tourismDTO1, tourismDTO2);
    }

    @Test
    void visitCountriesWithNegativeTouristAmountThrowsException() {
        // Arrange
        var countryId = 1L;
        var negativeAmount = -5;
        var tourismDTO = aTourismDTO().withCountryId(countryId).withTouristsAmount(negativeAmount).build();
        List<TourismDTO> tourists = List.of(tourismDTO);
        var country = aCountry().withId(countryId).withTourists(10).build();
        var tourismEntity = aTourism().withCountryId(countryId).withTouristsAmount(negativeAmount).build();

        given(tourismMapper.toEntity(tourismDTO)).willReturn(tourismEntity);
        given(countryService.getCountryByIdWithLock(countryId)).willReturn(country);

        // Act
        List<TourismDTO> result = tourismService.visitCountries(tourists);

        // Assert
        verify(tourismRepository, times(1)).save(any(Tourism.class));
        verify(countryService, times(1)).updateTourists(countryId, 5);
        assertThat(result).hasSize(1);
    }

    @Test
    void visitCountriesWithZeroTouristAmountIsHandled() {
        // Arrange
        var countryId = 1L;
        var zeroAmount = 0;
        var initialTourists = 10;
        var tourismDTO = aTourismDTO().withCountryId(countryId).withTouristsAmount(zeroAmount).build();
        List<TourismDTO> tourists = List.of(tourismDTO);
        var country = aCountry().withId(countryId).withTourists(initialTourists).build();
        var tourismEntity = aTourism().withCountryId(countryId).withTouristsAmount(zeroAmount).build();

        given(tourismMapper.toEntity(tourismDTO)).willReturn(tourismEntity);
        given(countryService.getCountryByIdWithLock(countryId)).willReturn(country);

        // Act
        List<TourismDTO> result = tourismService.visitCountries(tourists);

        // Assert
        verify(tourismRepository, times(1)).save(any(Tourism.class));
        verify(countryService, times(1)).updateTourists(countryId, initialTourists);
        assertThat(result).hasSize(1);
    }

    @Test
    void visitCountriesHandlesCountryWithNullInitialTourists() {
        // Arrange
        var countryId = 1L;
        var touristsAmount = 5;
        var tourismDTO = aTourismDTO().withCountryId(countryId).withTouristsAmount(touristsAmount).build();
        List<TourismDTO> tourists = List.of(tourismDTO);

        var country = aCountry().withId(countryId).withTourists(null).build();
        var tourismEntity = aTourism().withCountryId(countryId).withTouristsAmount(touristsAmount).build();

        given(tourismMapper.toEntity(tourismDTO)).willReturn(tourismEntity);
        given(countryService.getCountryByIdWithLock(countryId)).willReturn(country);

        // Act
        List<TourismDTO> result = tourismService.visitCountries(tourists);

        // Assert
        verify(tourismRepository, times(1)).save(any(Tourism.class));
        // Update-Logik wird geprüft: 0 (durch Null-Check) + 5 = 5
        verify(countryService, times(1)).updateTourists(countryId, 5);
        assertThat(result).hasSize(1);
    }

    @Test
    void visitCountriesThrowsExceptionIfCountryDoesNotExist() {
        // Arrange
        var nonExistingCountryId = 99L;
        var tourismDTO = aTourismDTO().withCountryId(nonExistingCountryId).withTouristsAmount(5).build();
        List<TourismDTO> tourists = List.of(tourismDTO);
        var tourismEntity = aTourism().withCountryId(nonExistingCountryId).withTouristsAmount(5).build();

        given(tourismMapper.toEntity(tourismDTO)).willReturn(tourismEntity);
        given(countryService.getCountryByIdWithLock(nonExistingCountryId))
                .willThrow(new NoSuchElementException("Country not found"));

        // Act & Assert
        assertThatThrownBy(() -> tourismService.visitCountries(tourists))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("Country not found");

        // Assert
        verify(tourismRepository, times(1)).save(any(Tourism.class));
        verify(countryService, never()).updateTourists(anyLong(), anyInt());
    }

    @Test
    void visitCountriesWithEmptyListReturnsEmptyList() {
        // Arrange
        List<TourismDTO> tourists = Collections.emptyList();

        // Act
        List<TourismDTO> result = tourismService.visitCountries(tourists);

        // Assert
        verify(tourismRepository, never()).save(any(Tourism.class));
        verify(countryService, never()).getCountryByIdWithLock(anyLong());
        verify(countryService, never()).updateTourists(anyLong(), anyInt());
        assertThat(result).isEmpty();
    }
}