package com.tnt.skipper.model.area;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Where;

import java.util.Set;

/**
 *
 * @author TnT
 *
 */
@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "skp_area_group", indexes = {
    @Index(columnList = "id", name = "area_group_id_idx")
})
public class AreaGroup extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

	@Column
	private String code;

	@OneToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "areaGroup")
	@Where(clause = "status = 'ACTIVE'")
    @ToString.Exclude
    private Set<Area> areas;
}
