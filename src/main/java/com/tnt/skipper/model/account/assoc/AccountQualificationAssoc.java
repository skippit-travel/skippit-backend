package com.tnt.skipper.model.account.assoc;

import com.tnt.skipper.model.qualification.Qualification;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_account_qualification_assoc", indexes = {
		@Index(columnList = "id", name = "account_qualification_assoc_id_idx"),
		@Index(columnList = "qualification_fk", name = "account_qualification_assoc_qualification_fk_idx")
})
public class AccountQualificationAssoc implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @ManyToOne
    @JoinColumn(name = "qualification_fk")
    private Qualification qualification;

    @Column(name = "other")
    private String other;
}
