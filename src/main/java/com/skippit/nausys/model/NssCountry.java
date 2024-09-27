package com.skippit.nausys.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Entity(name = "NausysCountry")
@Table(name = "nss_country", indexes = {
//        @Index(columnList = "id", name = "yacht_id_idx"),
        @Index(columnList = "nausys_id", name = "country_nausys_id_idx")
})
public class NssCountry extends BaseModel {

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    private String code;
    private String code2;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation name;

    @Override
    @JsonIgnore
    public Long getId() {
        return nausysId;
    }
}
