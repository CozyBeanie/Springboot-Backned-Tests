package ch.postfinance.ccyp.testbackend.repository;

import ch.postfinance.ccyp.testbackend.domain.PopularCountriesData;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PopularCountriesDataRepository extends JpaRepository<PopularCountriesData, Long> {
    PopularCountriesData findFirstByNameOrderByTimeDesc(String name);
}
