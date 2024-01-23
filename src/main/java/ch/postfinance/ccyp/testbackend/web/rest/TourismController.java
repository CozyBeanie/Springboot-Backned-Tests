package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.service.TourismService;
import ch.postfinance.ccyp.testbackend.service.dto.TourismDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/tourists")
public class TourismController {
    private final TourismService tourismService;

    @Autowired
    public TourismController(TourismService tourismService) {
        this.tourismService = tourismService;
    }

    @PostMapping
    public ResponseEntity<List<TourismDTO>> visitCountries(@RequestBody List<TourismDTO> tourists) throws JsonProcessingException {
        List<TourismDTO> tourism = tourismService.visitCountries(tourists);
        return ResponseEntity.ok(tourism);
    }
}
