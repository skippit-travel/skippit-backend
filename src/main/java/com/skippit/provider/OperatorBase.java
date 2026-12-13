package com.skippit.provider;

import com.skippit.common.BaseModel;
import com.skippit.common.Translation;
import com.skippit.location.Place;
import com.skippit.yacht.Operator;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

import java.time.LocalTime;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_operator_base")
public class OperatorBase extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_operator_base_generator")
    @SequenceGenerator(name = "skp_operator_base_generator", sequenceName = "skp_operator_base_seq")
    private Long id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operator_fk")
    private Operator operator;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_fk")
    private Place place;

    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private Double latitude;
    private Double longitude;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Translation returnNote;
}
