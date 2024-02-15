package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.service.TourismService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.reset;

@ExtendWith(SpringExtension.class)
@WebMvcTest(TourismController.class)
class TourismControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private TourismService tourismService;

    @AfterEach
    void resetMocks() {
        reset(tourismService);
    }

    @Test
    @Disabled
    void testSomethingOrTheOtherShouldDoSomething() {
        // hic sunt dracones
    }
}