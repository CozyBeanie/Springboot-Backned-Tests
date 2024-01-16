package ch.postfinance.ccyp.testbackend.repository;

import ch.postfinance.ccyp.testbackend.domain.TouristGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TouristGroupRepository extends JpaRepository<TouristGroup, Long> {
    List<TouristGroup> findByTimeAfter(LocalDateTime lastMonth);
}
