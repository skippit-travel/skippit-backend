package com.skippit.provider;

import com.skippit.common.BaseModel;
import com.skippit.location.Country;
import com.skippit.location.Place;
import com.skippit.yacht.Operator;
import com.skippit.yacht.Vessel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_external_ref")
public class ExternalRef extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_external_ref_generator")
    @SequenceGenerator(name = "skp_external_ref_generator", sequenceName = "skp_external_ref_seq")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "connection_fk")
    private ProviderConnection connection;

    @Enumerated(EnumType.STRING)
    private ExternalRefKind kind;

    private String scope;

    private String externalKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vessel_fk")
    private Vessel vessel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operator_fk")
    private Operator operator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_fk")
    private Country country;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_fk")
    private Place place;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "base_fk")
    private OperatorBase base;

    private boolean excluded;

    private boolean reviewed;

    private String evidence;

    private String fingerprint;
}
