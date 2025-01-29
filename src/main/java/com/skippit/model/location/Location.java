package com.skippit.model.location;

import com.skippit.model.base.BaseModel;
import com.skippit.model.base.Translation;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.Type;

@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_location", indexes = {
    @Index(columnList = "id", name = "skp_location_id_idx"),
    @Index(columnList = "region_fk", name = "skp_location_region_fk_idx")
})
public class Location extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_location_generator")
    @SequenceGenerator(name = "skp_location_generator", sequenceName = "skp_location_seq")
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    private String code;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation name;

    private Float latitude;
    private Float longitude;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "region_fk")
    private Region region;

    @OneToOne(mappedBy = "location")
    @JoinColumn(insertable = false, updatable = false)
    @SQLRestriction("source = 'NAUSYS")
    private LocationMapping nausysMapping;

    @Override
    public Long getId() {
        return id;
    }
}
