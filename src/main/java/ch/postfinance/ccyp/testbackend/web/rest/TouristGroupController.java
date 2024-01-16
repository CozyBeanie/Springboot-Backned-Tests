package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.service.TouristGroupService;
import ch.postfinance.ccyp.testbackend.service.dto.TouristGroupDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/tourists")
public class TouristGroupController {
    private final TouristGroupService touristGroupService;

    @Autowired
    public TouristGroupController(TouristGroupService touristGroupService) {
        this.touristGroupService = touristGroupService;
    }

    @PostMapping
    public ResponseEntity<List<TouristGroupDTO>> visitCountries(@RequestBody List<TouristGroupDTO> tourists) {
        List<TouristGroupDTO> touristGroups = touristGroupService.visitCountries(tourists);
        return ResponseEntity.ok(touristGroups);
    }
}
