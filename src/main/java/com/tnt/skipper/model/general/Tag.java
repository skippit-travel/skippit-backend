package com.tnt.skipper.model.general;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_tag", indexes = {
		@Index(columnList = "id", name = "tag_id_idx")
})
public class Tag extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

	@Column(unique = true)
	private String title;
}
