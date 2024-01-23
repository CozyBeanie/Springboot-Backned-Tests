package ch.postfinance.ccyp.testbackend.repository;

import ch.postfinance.ccyp.testbackend.domain.Tourism;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TourismRepository extends JpaRepository<Tourism, Long> {
    List<Tourism> findByTimeAfter(LocalDateTime lastMonth);
}
