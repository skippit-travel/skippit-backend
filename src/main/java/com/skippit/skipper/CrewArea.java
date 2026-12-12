package com.skippit.skipper;

import com.skippit.location.Country;
import com.skippit.location.GeoRef;
import com.skippit.location.Place;
import com.skippit.location.PlaceTree;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_crew_area")
public class CrewArea {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_crew_area_generator")
    @SequenceGenerator(name = "skp_crew_area_generator", sequenceName = "skp_crew_area_seq")
    @Column(name = "id", insertable = false, updatable = false)
    private Long id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crew_fk")
    private Skipper skipper;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose")
    private AreaPurpose purpose;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_fk")
    private Country country;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_fk")
    private Place place;

    public static CrewArea of(Skipper skipper, AreaPurpose purpose, GeoRef ref, PlaceTree tree) {
        return CrewArea.builder()
                .skipper(skipper)
                .purpose(purpose)
                .country(ref.country() ? tree.country(ref.id()).orElseThrow() : null)
                .place(ref.country() ? null : tree.place(ref.id()).orElseThrow())
                .build();
    }

    public GeoRef ref() {
        return country != null ? GeoRef.of(country) : GeoRef.of(place);
    }
}
