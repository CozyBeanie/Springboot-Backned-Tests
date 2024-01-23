package ch.postfinance.ccyp.testbackend.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;


@Entity
@Data
@Table
public class TourismTrend {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="tourism_trend_id")
    private Long id;

    private Long countryId;

    @Column(columnDefinition = "TEXT")
    private String countryTourismTrend;

}
