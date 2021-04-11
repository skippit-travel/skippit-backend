package com.tnt.skipper.model.file;

import com.tnt.skipper.model.user.User;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

/**
 * @author TnT
 */
@Data
@NoArgsConstructor
@RequiredArgsConstructor
@ToString(exclude = { "file", "user" })
@Entity
@Table(name = "skp_file_user_assoc", indexes = {
        @Index(columnList = "file_fk,user_fk", name = "file_user_assoc_idx"),
        @Index(columnList = "file_fk", name = "file_user_assoc_file_fk_idx"),
        @Index(columnList = "user_fk", name = "file_user_assoc_user_fk_idx")
})
public class FileUserAssoc {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("fileFk")
    @JoinColumn(name = "file_fk")
    private SkippitFile file;

    @NonNull
    @ManyToOne
    @MapsId("userFk")
    @JoinColumn(name = "user_fk")
    private User user;

    @Data
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "file_fk")
        private Long fileFk;

        @Column(name = "user_fk")
        private Long userFk;
    }
}
