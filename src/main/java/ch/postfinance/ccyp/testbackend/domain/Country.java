package ch.postfinance.ccyp.testbackend.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
@Table(name="country")
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="country_id")
    private Long id;

    @Column
    private String name;

    @Column
    private String capital;

    @Column
    private String currency;

    @Column
    private long population;

    @Column
    private String countryCode;

    @Column(name="flag_image_url")
    private String flag;

    private Integer tourists;

    private String tourismTrend;

    @Column(name="days_until_100_tourists")
    private Integer daysUntil100Tourists;

    @OneToMany(mappedBy = "country", fetch = FetchType.EAGER)
    private List<City> cities;
}
