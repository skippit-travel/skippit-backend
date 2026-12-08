package com.skippit.model.product.skipper.assoc;

import com.skippit.model.product.skipper.Skipper;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.qualification.Qualification;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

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
public class SkipperQualificationAssoc implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_crew_qualification_assoc_generator")
    @SequenceGenerator(name = "skp_crew_qualification_assoc_generator", sequenceName = "skp_crew_qualification_assoc_seq")
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @ManyToOne
    @JoinColumn(name = "crew_fk")
    private Skipper skipper;

    @ManyToOne
    @JoinColumn(name = "qualification_fk")
    private Qualification qualification;

    @Column(name = "other")
    private String other;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "photo_fk", referencedColumnName = "id")
    private SkippitFile photo;
}
