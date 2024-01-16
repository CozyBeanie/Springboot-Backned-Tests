package ch.postfinance.ccyp.testbackend.domain;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class ChartData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="chart_data_id")
    private Long id;

    private String name;

    private String data;

    private LocalDateTime time;
}
