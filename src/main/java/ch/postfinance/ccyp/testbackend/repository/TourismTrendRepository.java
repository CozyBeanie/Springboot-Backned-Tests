package ch.postfinance.ccyp.testbackend.repository;

import ch.postfinance.ccyp.testbackend.domain.TourismTrend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TourismTrendRepository extends JpaRepository<TourismTrend, Long> {
    public Optional<TourismTrend> findTourismTrendByCountryId(Long countryId);
}
