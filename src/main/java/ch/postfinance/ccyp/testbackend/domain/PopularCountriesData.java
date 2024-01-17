package ch.postfinance.ccyp.testbackend.domain;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name="popular_countries")
public class PopularCountriesData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="chart_data_id")
    private Long id;

    private String name;

    @Column(columnDefinition = "TEXT")
    private String chartData;

    private LocalDateTime time;

    private Integer totalTourists;

    @Column(columnDefinition = "TEXT")
    private String touristsByCountry;
}
