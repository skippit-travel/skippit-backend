package com.tnt.skipper.model.account.assoc;

import com.tnt.skipper.model.account.Account;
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
@ToString(exclude = {"user", "account"})
@Entity
@Table(name = "skp_user_account_assoc", indexes = {
        @Index(columnList = "user_fk,account_fk", name = "user_account_assoc_idx"),
        @Index(columnList = "user_fk", name = "user_account_assoc_user_fk_idx"),
        @Index(columnList = "account_fk", name = "user_account_assoc_account_fk_idx")
})
public class UserAccountAssoc {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("userFk")
    @JoinColumn(name = "user_fk")
    private User user;

    @NonNull
    @ManyToOne
    @MapsId("accountFk")
    @JoinColumn(name = "account_fk")
    private Account account;

    @Data
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "user_fk")
        private Long userFk;

        @Column(name = "account_fk")
        private Long accountFk;
    }
}
