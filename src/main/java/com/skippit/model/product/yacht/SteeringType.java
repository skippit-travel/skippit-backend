package com.skippit.model.product.yacht;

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
@Table(name = "ycht_steering_type", indexes = {
    @Index(columnList = "id", name = "ycht_steering_type_id_idx")
})
public class SteeringType extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ycht_steering_type_generator")
    @SequenceGenerator(name = "ycht_steering_type_generator", sequenceName = "ycht_steering_type_seq")
    @Column(name = "id", insertable = false, updatable = false)
    private Long id;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation name;

    @Override
    public Long getId() {
        return id;
    }
}
