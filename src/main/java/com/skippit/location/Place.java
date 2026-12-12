package com.skippit.location;

import com.skippit.common.BaseModel;
import com.skippit.common.Translation;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_place")
public class Place extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_place_generator")
    @SequenceGenerator(name = "skp_place_generator", sequenceName = "skp_place_seq")
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind")
    private PlaceKind kind;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_fk")
    private Country country;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_fk")
    private Place parent;

    @Enumerated(EnumType.STRING)
    @Column(name = "parent_kind")
    private PlaceKind parentKind;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Translation name;

    @Builder.Default
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private List<String> aliases = new ArrayList<>();

    private Double latitude;
    private Double longitude;

    @Override
    public Long getId() {
        return id;
    }
}
