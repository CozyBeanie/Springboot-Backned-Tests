package ch.postfinance.ccyp.testbackend.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class TouristGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="tourist_group_id")
    private Long id;

    private Long countryId;

    private LocalDateTime time;

    private int groupSize;


}
