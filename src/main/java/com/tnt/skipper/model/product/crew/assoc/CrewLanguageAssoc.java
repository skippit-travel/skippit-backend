package com.tnt.skipper.model.product.crew.assoc;

import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.language.Language;
import lombok.*;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@RequiredArgsConstructor
@ToString(exclude = {"crew", "language"})
@Entity
@Table(name = "skp_crew_language_assoc", indexes = {
        @Index(columnList = "crew_fk,language_fk", name = "crew_language_assoc_idx"),
        @Index(columnList = "crew_fk", name = "crew_language_assoc_crew_fk_idx"),
        @Index(columnList = "language_fk", name = "crew_language_assoc_language_fk_idx")
})
public class CrewLanguageAssoc {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("crewFk")
    @JoinColumn(name = "crew_fk")
    private Crew crew;

    @NonNull
    @ManyToOne
    @MapsId("languageFk")
    @JoinColumn(name = "language_fk")
    private Language language;

    @Data
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "crew_fk")
        private Long crewFk;

        @Column(name = "language_fk")
        private Long languageFk;
    }
}
