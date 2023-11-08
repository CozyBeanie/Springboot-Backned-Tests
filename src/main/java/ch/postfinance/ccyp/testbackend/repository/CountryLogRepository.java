package ch.postfinance.ccyp.testbackend.repository;

import ch.postfinance.ccyp.testbackend.domain.CountryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CountryLogRepository extends JpaRepository<CountryLog, Long> {
    List<CountryLog> findAllByCountryId(Long countryId);
}
