package com.skippit.nausys.model;

import com.skippit.model.base.BaseModel;
import com.skippit.model.base.Translation;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "nss_location", indexes = {
//        @Index(columnList = "id", name = "yacht_id_idx"),
        @Index(columnList = "nausys_id", name = "location_nausys_id_idx"),
        @Index(columnList = "region_fk", name = "location_region_fk_idx")
})
public class NssLocation extends BaseModel {

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation name;

    private Float latitude;
    private Float longitude;

    @ManyToOne
    @JoinColumn(name = "region_fk")
    private NssRegion region;

    @Override
    public Long getId() {
        return nausysId;
    }
}
