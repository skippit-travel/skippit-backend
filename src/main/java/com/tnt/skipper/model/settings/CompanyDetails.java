package com.tnt.skipper.model.settings;

import com.tnt.skipper.model.area.Country;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.product.crew.Phone;
import com.tnt.skipper.model.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.thymeleaf.util.StringUtils;

import java.util.List;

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
        @Index(columnList = "id", name = "company_details_id_idx"),
        @Index(columnList = "country_fk", name = "company_details_country_fk_idx"),
        @Index(columnList = "logo_fk", name = "company_details_logo_fk_idx"),
        @Index(columnList = "user_fk", name = "company_details_user_fk_idx")
})
public class CompanyDetails extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_company_details_generator")
    @SequenceGenerator(name = "skp_company_details_generator", sequenceName = "skp_company_details_seq")
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Column private String registeredName;
    @Column private String brandName;

    @ManyToOne
    @JoinColumn(name = "country_fk")
    private Country country;

    @Column private String state;
    @Column private String city;
    @Column private String zip;
    @Column private String address;
    @Column private String address2;
    @Embedded private Phone phone;
    @Column private String email;
    @Column private String vatCode;
    @Column private String vatNumber;
    @Column private String directorName;
    @Column private String website;

    @OneToOne(cascade = CascadeType.REMOVE, orphanRemoval = true)
    @JoinColumn(name = "logo_fk", referencedColumnName = "id")
    private SkippitFile logo;

    @ManyToOne
    @JoinColumn(name = "user_fk")
    private User user;

    @OneToMany(mappedBy = "company")
    private List<Crew> crews;

    public String getName() {
        if (!StringUtils.isEmpty(registeredName)) return registeredName;
        return "Company #".concat(id.toString());
    }
}
