package ch.postfinance.ccyp.testbackend.repository;

import ch.postfinance.ccyp.testbackend.domain.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {
}
