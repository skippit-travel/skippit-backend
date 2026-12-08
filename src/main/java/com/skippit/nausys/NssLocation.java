package com.skippit.nausys;

import com.skippit.common.BaseModel;
import com.skippit.common.Translation;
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
        @Index(columnList = "nausys_id", name = "location_nausys_id_idx")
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

    @Override
    public Long getId() {
        return nausysId;
    }
}
