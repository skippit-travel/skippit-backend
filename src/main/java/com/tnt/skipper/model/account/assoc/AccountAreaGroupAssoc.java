package com.tnt.skipper.model.account.assoc;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.area.AreaGroup;
import lombok.*;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor(force = true)
@RequiredArgsConstructor
@ToString(exclude = {"account", "areaGroup"})
@Entity
@Table(name = "skp_account_area_group_assoc", indexes = {
        @Index(columnList = "account_fk,area_group_fk", name = "account_area_group_assoc_idx"),
        @Index(columnList = "account_fk", name = "account_area_group_assoc_account_fk_idx"),
        @Index(columnList = "area_group_fk", name = "account_area_group_assoc_area_group_fk_idx"),
})
public class AccountAreaGroupAssoc {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("accountFk")
    @JoinColumn(name = "account_fk")
    private Account account;

    @NonNull
    @ManyToOne
    @MapsId("areaGroupFk")
    @JoinColumn(name = "area_group_fk")
    private AreaGroup areaGroup;

    @Data
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "account_fk")
        private Long accountFk;

        @Column(name = "area_group_fk")
        private Long areaGroupFk;
    }
}
