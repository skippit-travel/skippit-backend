package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.skippit.common.BaseModel;
import com.skippit.common.Status;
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
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_country", indexes = {
        @Index(columnList = "id", name = "skp_country_id_idx")
})
public class Country extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_country_generator")
    @SequenceGenerator(name = "skp_country_generator", sequenceName = "skp_country_seq")
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    private String iso;
    private String code;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation name;

    @Column(name = "market_enabled")
    private boolean marketEnabled;

    @Override
    @JsonIgnore
    public Long getId() {
        return id;
    }

    public boolean isOpenMarket() {
        return marketEnabled && anyStatus(Status.ACTIVE);
    }
}
