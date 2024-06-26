package ch.postfinance.ccyp.testbackend.web.rest;

import ch.postfinance.ccyp.testbackend.service.CityService;
import ch.postfinance.ccyp.testbackend.service.CountryService;
import ch.postfinance.ccyp.testbackend.service.dto.CityDTO;
import ch.postfinance.ccyp.testbackend.service.dto.CountryDTO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/city")
@AllArgsConstructor
@ResponseBody
@Slf4j
public class CityController {
    private final CityService cityService;
    private final CountryService countryService;

    @GetMapping("/country/{countryId}")
    public List<CityDTO> getAllCitiesForCountry(@PathVariable Long countryId) {
        CountryDTO byId = countryService.findById(countryId);
        if (byId == null) {return Collections.emptyList();}
        return cityService.findAllByCountryCode(byId.getCountryCode());
    }

    @GetMapping("/{geonameId}")
    public CityDTO getByGeonameId(@PathVariable Long geonameId) {
        return cityService.getByGeonameId(geonameId);
    }

    @PostMapping("/country/{countryId}")
    public List<CityDTO> createCities(@PathVariable Long countryId, @RequestBody List<CityDTO> cities) {
        log.info("Number of cities: " + cities.size());
        return cityService.saveOrUpdateAllCities(countryId, cities);
    }
}
