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
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "nss_yacht_category", indexes = {
//        @Index(columnList = "id", name = "yacht_id_idx"),
        @Index(columnList = "nausys_id", name = "yacht_category_nausys_id_idx")
})
public class NssYachtCategory extends BaseModel {

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation name;

    @Override
    public Long getId() {
        return nausysId;
    }
}
