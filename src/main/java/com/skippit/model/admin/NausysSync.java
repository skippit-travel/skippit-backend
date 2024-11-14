package com.skippit.model.admin;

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
@Table(name = "skp_nausys_sync", indexes = {
        @Index(columnList = "id", name = "skp_nausys_sync_id_idx"),
})
public class NausysSync extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    private Long id;

    @Enumerated(EnumType.STRING)
    private NausysSyncType type;

    public static NausysSync of(NausysSyncType type) {
        return NausysSync.builder()
                .type(type)
                .build();
    }
}
