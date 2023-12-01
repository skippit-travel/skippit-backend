package com.tnt.skipper.model.product.crew.assoc;

import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.qualification.Qualification;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/**
 * @author TnT
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_crew_qualification_assoc", indexes = {
		@Index(columnList = "id", name = "crew_qualification_assoc_id_idx"),
		@Index(columnList = "crew_fk", name = "crew_qualification_assoc_crew_fk_idx"),
		@Index(columnList = "qualification_fk", name = "crew_qualification_assoc_qualification_fk_idx"),
		@Index(columnList = "photo_fk", name = "crew_qualification_assoc_photo_fk_idx")
})
public class CrewQualificationAssoc implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_crew_qualification_assoc_generator")
    @SequenceGenerator(name = "skp_crew_qualification_assoc_generator", sequenceName = "skp_crew_qualification_assoc_seq")
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @ManyToOne
    @JoinColumn(name = "crew_fk")
    private Crew crew;

    @ManyToOne
    @JoinColumn(name = "qualification_fk")
    private Qualification qualification;

    @Column(name = "other")
    private String other;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "photo_fk", referencedColumnName = "id")
    private SkippitFile photo;
}
