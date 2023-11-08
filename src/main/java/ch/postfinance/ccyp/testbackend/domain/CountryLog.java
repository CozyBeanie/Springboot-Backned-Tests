package ch.postfinance.ccyp.testbackend.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "country_log")
public class CountryLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "country_id")
    private Country country;

    @Column(name="user_name")
    private String user;

    @Column
    private LocalDateTime time;

    @Column
    private String changes;
}

