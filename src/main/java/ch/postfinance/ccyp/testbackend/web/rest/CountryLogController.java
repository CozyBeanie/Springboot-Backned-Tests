package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.service.CountryLogService;
import ch.postfinance.ccyp.testbackend.service.dto.CountryLogDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/logs")
public class CountryLogController {
    private final CountryLogService logService;

    @Autowired
    public CountryLogController(CountryLogService logService) {
        this.logService = logService;
    }

    @GetMapping()
    public ResponseEntity<List<CountryLogDTO>> getAll() {
        List<CountryLogDTO> logs = logService.findAll();
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/{countryId}")
    public ResponseEntity<List<CountryLogDTO>> getAllByCountryId(@PathVariable Long countryId) {
        List<CountryLogDTO> logs = logService.findAllByCountryId(countryId);
        return ResponseEntity.ok(logs);
    }

    @PostMapping
    public ResponseEntity<CountryLogDTO> create(@RequestBody CountryLogDTO countryLogDTO) {
        CountryLogDTO createdLog = logService.create(countryLogDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdLog);
    }
}
