package ch.postfinance.ccyp.testbackend.web.rest;

import static ch.postfinance.ccyp.testbackend.domain.CountryBuilder.aCountry;
import static ch.postfinance.ccyp.testbackend.service.dto.CountryDTOBuilder.aCountryDTO;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.hamcrest.CoreMatchers.is;

import ch.postfinance.ccyp.testbackend.domain.Country;
import ch.postfinance.ccyp.testbackend.domain.CountryBuilder;
import ch.postfinance.ccyp.testbackend.service.CountryService;
import ch.postfinance.ccyp.testbackend.service.dto.CountryDTO;
import ch.postfinance.ccyp.testbackend.service.dto.CountryDTOBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.NoSuchElementException;

@ExtendWith(SpringExtension.class)
@WebMvcTest(CountryController.class)
class CountryControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private CountryService countryService;

    @AfterEach
    void resetMocks() {
        reset(countryService);
    }

    @Test
    void getAllSucceedsWithListOfCountries() throws Exception {
        // arrange
        CountryDTO sweden = aCountryDTO().withId(1L).withName("Sweden").build();
        CountryDTO norway = aCountryDTO().withId(2L).withName("Norway").build();
        given(countryService.findAll()).willReturn(List.of(sweden, norway));


        // act
        mvc.perform(get("/api/country"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name", is(sweden.getName())))
                .andExpect(jsonPath("$[1].name", is(norway.getName())));

        verify(countryService).findAll();
    }

    @Test
    void gettingAnExistingCountrySucceeds() throws Exception {
        long countryId = 1L;
        CountryDTO sweden = aCountryDTO().withId(countryId).withName("Sweden").build();
        given(countryService.findById(countryId)).willReturn(sweden);

        mvc.perform(get("/api/country/{id}", countryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is(sweden.getName())));

        verify(countryService).findById(countryId);
    }

    @Test
    void gettingAnNotExistingCountryGivesNotFoundResponse() throws Exception {
        given(countryService.findById(anyLong())).willReturn(null);
        mvc.perform(get("/api/country/{id}", 42))
                .andExpect(status().is(404));

        verify(countryService).findById(anyLong());
    }

}