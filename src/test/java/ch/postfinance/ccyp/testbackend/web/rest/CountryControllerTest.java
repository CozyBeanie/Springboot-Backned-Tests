package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.service.CountryService;
import ch.postfinance.ccyp.testbackend.service.dto.CountryDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static ch.postfinance.ccyp.testbackend.service.dto.CountryDTOBuilder.aCountryDTO;
import static org.hamcrest.CoreMatchers.is;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@WebMvcTest(CountryController.class)
class CountryControllerTest {

    // This test uses BDDMockito for mocking. Therefore, the syntax for mocking is
    // given(mock.method()).willReturn(...);
    // given(mock.method()).willAnswer(...);
    // given(mock.method()).willThrow(...);
    // willDoNothing().given(mock).voidMethod(...);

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
        // given
        CountryDTO sweden = aCountryDTO().withId(1L).withName("Sweden").build();
        CountryDTO norway = aCountryDTO().withId(2L).withName("Norway").build();

        // Stubbing (defining the behavior) of the mock
        given(countryService.findAll()).willReturn(List.of(sweden, norway));
        willDoNothing().given(countryService).delete(anyLong());

        // when
        mvc.perform(get("/api/country"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name", is(sweden.getName())))
                .andExpect(jsonPath("$[1].name", is(norway.getName())));

        // then
        then(countryService).should().findAll(); // countryService.findAll() is called exactly once
        then(countryService).should(only()).findAll(); // countryService.findAll() is the only method called
        then(countryService).shouldHaveNoMoreInteractions(); // there are no more interactions on the mock we haven't verified above
    }

    @Test
    void gettingAnExistingCountrySucceeds() throws Exception {
        // given
        long countryId = 1L;
        CountryDTO sweden = aCountryDTO().withId(countryId).withName("Sweden").build();
        given(countryService.findById(countryId)).willReturn(sweden);

        // when
        mvc.perform(get("/api/country/{id}", countryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is(sweden.getName())));

        // then
        // countryService.findById(..) with the given countryId was called at least once
        then(countryService).should(atLeastOnce()).findById(countryId);
    }

    @Test
    void gettingAnNotExistingCountryGivesNotFoundResponse() throws Exception {
        // given
        given(countryService.findById(anyLong())).willReturn(null);

        // when
        mvc.perform(get("/api/country/{id}", 42))
                .andExpect(status().is(404));

        // then
        // countryService.findById(..) was called exactly once with an arbitrary value for "id"
        then(countryService).should().findById(anyLong());
    }

}