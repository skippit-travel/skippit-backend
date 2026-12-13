package com.skippit.yacht;

import com.skippit.common.BaseModel;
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
@Table(name = "skp_operator")
public class Operator extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_operator_generator")
    @SequenceGenerator(name = "skp_operator_generator", sequenceName = "skp_operator_seq")
    private Long id;

    private String name;
    private String phone;
    private String email;
}
