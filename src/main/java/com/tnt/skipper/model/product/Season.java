package com.tnt.skipper.model.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_season", indexes = {
//        @Index(columnList = "id", name = "yacht_id_idx"),
        @Index(columnList = "nausys_id", name = "season_nausys_id_idx"),
        @Index(columnList = "company_fk", name = "season_company_fk_idx")
})
public class Season extends BaseModel {
    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    private String season;

    @Column(name = "date_from")
    private LocalDate from;

    @Column(name = "date_to")
    private LocalDate to;
    private Boolean defaultSeason;

    @ManyToOne
    @JoinColumn(name = "company_fk")
    private CharterCompany charterCompany;

    @ManyToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY)
    @JoinTable(
            name = "skp_season_location_assoc",
            joinColumns = @JoinColumn(name = "season_fk", referencedColumnName = "nausys_id"),
            inverseJoinColumns = @JoinColumn(name = "location_fk", referencedColumnName = "nausys_id")
    )
    private List<Location> locations;

    @Override
    @JsonIgnore
    public Long getId() {
        return nausysId;
    }
}
