package com.skippit.model.product.yacht;

import com.skippit.model.base.BaseModel;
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
@Table(name = "ycht_builder", indexes = {
    @Index(columnList = "id", name = "ycht_builder_id_idx"),
})
public class YachtBuilder extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ycht_builder_generator")
    @SequenceGenerator(name = "ycht_builder_generator", sequenceName = "ycht_builder_seq")
    @Column(name = "id", insertable = false, updatable = false)
    private Long id;

    private String name;

    @Override
    public Long getId() {
        return id;
    }
}
