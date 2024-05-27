package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.service.CityService;
import ch.postfinance.ccyp.testbackend.service.dto.CityDTO;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/city")
@AllArgsConstructor
@ResponseBody
public class CityController {
    private final CityService cityService;

    @GetMapping("/countrycode/{countryCode}")
    public List<CityDTO> getAllCitiesForCountry(@PathVariable String countryCode) {
        return cityService.findAllByCountryCode(countryCode);
    }

    @GetMapping("/{geonameId}")
    public CityDTO getByGeonameId(@PathVariable Long geonameId) {
        return cityService.getByGeonameId(geonameId);
    }

    @PostMapping()
    public List<CityDTO> createCities(@RequestBody List<CityDTO> cities) {
        return cityService.saveOrUpdateAllCities(cities);
    }
}
