package ch.postfinance.ccyp.testbackend.service;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.mapper.CountryMapper;
import ch.postfinance.ccyp.testbackend.repository.CountryRepository;
import ch.postfinance.ccyp.testbackend.service.dto.CountryDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static ch.postfinance.ccyp.testbackend.domain.CountryBuilder.aCountry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
class CountryServiceTest {

    // This test uses plain old Mockito for mocking. Therefore, the syntax for mocking is
    // when(mock.method()).thenReturn(...);
    // when(mock.method()).thenAnswer(...);
    // when(mock.method()).thenThrow(...);
    // doNothing().when(mock).voidMethod(...);


    @Mock
    private CountryRepository countryRepository;

    @Mock
    private EntityManager entityManager;

    @Spy
    private CountryMapper countryMapper = Mappers.getMapper(CountryMapper.class);

    @InjectMocks
    private CountryService service;

    @Captor
    private ArgumentCaptor<Country> countryArgumentCaptor;

    @BeforeEach
    void setUp() {
        service.setEntityManager(entityManager);
    }

    @Test
    void testFindingCountryByIdGetsFromRepositoryAndMappsToDto() {
        // arrange
        long countryId = 1L;
        var se = aCountry().withName("Sweden").withCapital("Stockholm").withId(countryId).build();

        // act
        when(countryRepository.findById(countryId)).thenAnswer(answer -> Optional.of(se));
        doNothing().when(countryRepository).delete(any());
        CountryDTO swedenDto = service.findById(1L);

        // assert
        assertThat(swedenDto.getName()).isEqualTo("Sweden");
        verify(countryRepository).findById(countryId);
        verify(countryMapper).toDto(any());
        verifyNoMoreInteractions(countryRepository);
    }


    @Test
    void savingTouristsOnACountrySavedUpdatedAmount() {
        // arrange
        long countryId = 23L;
        int initialTouristsAmount = 100;
        int newTouristAmount = 234;
        var se = aCountry().withName("Sweden").withTourists(initialTouristsAmount).withId(countryId).build();

        // act
        when(countryRepository.save(countryArgumentCaptor.capture())).thenAnswer(answer -> answer.getArgument(0));
        when(entityManager.find(Country.class, countryId, LockModeType.PESSIMISTIC_WRITE)).thenReturn(se);
        service.updateTourists(countryId, newTouristAmount);

        // assert
        Country capturedCountry = countryArgumentCaptor.getValue();
        assertThat(capturedCountry.getTourists()).isEqualTo(newTouristAmount);

    }

    @Test
    void gettingANonExistingCountryThrowsAnException() {
        // arrange
        long nonExistingCountryId = 12345L;
        when(countryRepository.findById(nonExistingCountryId)).thenReturn(Optional.empty());

        // act and assert
        assertThatThrownBy(
                () -> service.findById(nonExistingCountryId)
        ).isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining(String.valueOf(nonExistingCountryId));


    }


}