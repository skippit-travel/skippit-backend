package com.skippit.model.location;

import com.skippit.model.area.Area;
import com.skippit.model.base.BaseModel;
import com.skippit.model.base.Translation;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.Where;

import java.util.Set;

@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_region", indexes = {
    @Index(columnList = "id", name = "skp_region_id_idx"),
    @Index(columnList = "country_fk", name = "skp_region_country_fk_idx")
})
public class Region extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_region_generator")
    @SequenceGenerator(name = "skp_region_generator", sequenceName = "skp_region_seq")
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    private String code;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation name;

    @ManyToOne
    @JoinColumn(name = "country_fk")
    private Country country;

    @ToString.Exclude
    @SQLRestriction("status = 'ACTIVE'")
    @OneToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "region")
    private Set<Location> locations;

    @Override
    public Long getId() {
        return id;
    }
}
