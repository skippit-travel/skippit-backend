package com.tnt.skipper.model.area;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tnt.skipper.model.base.BaseModel;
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
@Table(name = "skp_country", indexes = {
        @Index(columnList = "id", name = "country_id_idx")
})
public class Country extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_country_generator")
    @SequenceGenerator(name = "skp_country_generator", sequenceName = "skp_country_seq")
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    private String iso;
    private String name;

    @Override
    @JsonIgnore
    public Long getId() {
        return id;
    }
}
