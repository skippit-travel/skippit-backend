package com.tnt.skipper.model.product.crew.assoc;

import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.user.User;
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
@ToString(exclude = {"user", "crew"})
@Entity
@Table(name = "skp_user_crew_assoc", indexes = {
        @Index(columnList = "user_fk,crew_fk", name = "user_crew_assoc_idx"),
        @Index(columnList = "user_fk", name = "user_crew_assoc_user_fk_idx"),
        @Index(columnList = "crew_fk", name = "user_crew_assoc_crew_fk_idx")
})
public class UserCrewAssoc {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("userFk")
    @JoinColumn(name = "user_fk")
    private User user;

    @NonNull
    @ManyToOne
    @MapsId("crewFk")
    @JoinColumn(name = "crew_fk")
    private Crew crew;

    @Data
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "user_fk")
        private Long userFk;

        @Column(name = "crew_fk")
        private Long crewFk;
    }
}
