package com.tnt.skipper.model.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tnt.skipper.model.base.BaseModel;
import com.vladmihalcea.hibernate.type.json.JsonType;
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
@Table(name = "skp_region", indexes = {
//        @Index(columnList = "id", name = "yacht_id_idx"),
        @Index(columnList = "nausys_id", name = "region_nausys_id_idx"),
        @Index(columnList = "country_fk", name = "region_country_fk_idx")
})
public class Region extends BaseModel {

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation name;

    @ManyToOne
    @JoinColumn(name = "country_fk")
    private Country country;

    @Override
    @JsonIgnore
    public Long getId() {
        return nausysId;
    }
}
