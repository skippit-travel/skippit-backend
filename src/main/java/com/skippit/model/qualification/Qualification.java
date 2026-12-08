package com.skippit.model.qualification;

import com.skippit.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_qualification", indexes = {
    @Index(columnList = "id", name = "qualification_id_idx"),
})
public class Qualification extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Column
    private String title;

    @Column
    private String country;

    @Column
    @Enumerated(EnumType.STRING)
    private QualificationType type;
}
