package com.tnt.skipper.model.account.assoc;

import com.tnt.skipper.model.account.Account;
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
@ToString(exclude = {"account", "language"})
@Entity
@Table(name = "skp_account_language_assoc", indexes = {
        @Index(columnList = "account_fk,language_fk", name = "account_language_assoc_idx"),
        @Index(columnList = "account_fk", name = "account_language_assoc_account_fk_idx"),
        @Index(columnList = "language_fk", name = "account_language_assoc_language_fk_idx")
})
public class AccountLanguageAssoc {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("accountFk")
    @JoinColumn(name = "account_fk")
    private Account account;

    @NonNull
    @ManyToOne
    @MapsId("languageFk")
    @JoinColumn(name = "language_fk")
    private Language language;

    @Data
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "account_fk")
        private Long accountFk;

        @Column(name = "language_fk")
        private Long languageFk;
    }
}
