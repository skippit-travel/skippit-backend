package com.tnt.skipper.model.account.assoc;

import com.tnt.skipper.model.account.Account;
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
@Table(name = "skp_account_qualification_assoc", indexes = {
		@Index(columnList = "id", name = "account_qualification_assoc_id_idx"),
		@Index(columnList = "account_fk", name = "account_qualification_assoc_account_fk_idx"),
		@Index(columnList = "qualification_fk", name = "account_qualification_assoc_qualification_fk_idx"),
		@Index(columnList = "photo_fk", name = "account_qualification_assoc_photo_fk_idx")
})
public class AccountQualificationAssoc implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @ManyToOne
    @JoinColumn(name = "account_fk")
    private Account account;

    @ManyToOne
    @JoinColumn(name = "qualification_fk")
    private Qualification qualification;

    @Column(name = "other")
    private String other;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "photo_fk", referencedColumnName = "id")
    private SkippitFile photo;
}
