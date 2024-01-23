package ch.postfinance.ccyp.testbackend.repository;

import ch.postfinance.ccyp.testbackend.domain.PopularCountries;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PopularCountriesRepository extends JpaRepository<PopularCountries, Long> {

    PopularCountries findFirstByOrderByTimeDesc();
}
