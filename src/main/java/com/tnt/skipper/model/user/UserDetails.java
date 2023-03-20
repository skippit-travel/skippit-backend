package com.tnt.skipper.model.user;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.file.SkippitFile;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Where;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_user_details", indexes = {
    @Index(columnList = "id", name = "user_details_id_idx")
})
public class UserDetails extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "birthdate")
    private LocalDate birthdate;

    @OneToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "userDetails")
    @Where(clause = "status = 'ACTIVE'")
    private Set<SkippitFile> photos = new HashSet<>();
}
