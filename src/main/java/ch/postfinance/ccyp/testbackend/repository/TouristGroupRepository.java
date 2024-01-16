package ch.postfinance.ccyp.testbackend.repository;

import ch.postfinance.ccyp.testbackend.domain.TouristGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TouristGroupRepository extends JpaRepository<TouristGroup, Long> {
}
