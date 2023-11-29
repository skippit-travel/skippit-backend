package com.tnt.skipper.model.settings;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 *
 * @author TnT
 *
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_company_details", indexes = {
        @Index(columnList = "id", name = "company_details_id_idx")
})
public class CompanyDetails extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Column
    private String name;

    @Column
    private String address;

    @Column
    private String vat;

    @ManyToOne
    @JoinColumn(name = "user_fk")
    private User user;
}
