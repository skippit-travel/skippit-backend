package com.tnt.skipper.model.file;

import com.tnt.skipper.model.account.Account;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

/**
 * @author TnT
 */
@Data
@NoArgsConstructor
@RequiredArgsConstructor
@ToString(exclude = { "file", "account" })
@Entity
@Table(name = "skp_file_account_assoc", indexes = {
        @Index(columnList = "file_fk,account_fk", name = "file_account_assoc_idx"),
        @Index(columnList = "file_fk", name = "file_account_assoc_file_fk_idx"),
        @Index(columnList = "account_fk", name = "file_account_assoc_account_fk_idx")
})
public class FileAccountAssoc {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("fileFk")
    @JoinColumn(name = "file_fk")
    private SkippitFile file;

    @NonNull
    @ManyToOne
    @MapsId("accountFk")
    @JoinColumn(name = "account_fk")
    private Account account;

    @Data
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "file_fk")
        private Long fileFk;

        @Column(name = "account_fk")
        private Long accountFk;
    }
}
