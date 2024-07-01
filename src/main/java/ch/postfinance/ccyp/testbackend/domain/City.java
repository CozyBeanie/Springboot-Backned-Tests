package ch.postfinance.ccyp.testbackend.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Data
public class City {
    @Id
    @Column(name="geoname_id")
    private Long geonameId;

    private String name;
    private String countryCode;
    private String latitude;
    private String longitude;

    @ManyToOne
    @JoinColumn(name = "country_id", nullable = false)
    @EqualsAndHashCode.Exclude
    private Country country;
}
