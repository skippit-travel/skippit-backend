package com.tnt.skipper.model.user;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.role.PermissionEnum;
import com.tnt.skipper.model.role.Role;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.hibernate.annotations.Where;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.util.StringUtils;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Entity
@Table(name = "skp_user",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
    },
    indexes = {
        @Index(columnList = "id", name = "user_id_idx"),
        @Index(columnList = "user_details_fk", name = "user_login_user_details_fk_idx")
})
@GenericGenerator(
    name = "SEQ_STORE",
    strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
    parameters = {
        @Parameter(name = "sequence_name", value = "user_id_seq"),
        @Parameter(name = "initial_value", value = "1"),
        @Parameter(name = "increment_size", value = "1")
    }
)
public class User extends BaseModel {

    @Column(name = "password_last_changed")
    private LocalDate passwordLastChanged;

    @Column(name = "confirmation_token")
    private String confirmationToken;

    @Column(name = "forgot_password_token")
    private String forgotPasswordToken;

    @Column(name = "last_login")
    protected ZonedDateTime lastLogin;

    @Embedded
    private Credentials credentials = new Credentials();

    @ManyToOne(cascade = { CascadeType.REMOVE })
    @JoinColumn(name = "user_details_fk")
    private UserDetails userDetails;

    @ManyToMany(cascade = CascadeType.DETACH)
    @JoinTable(
            name = "skp_user_role_assoc",
            joinColumns = @JoinColumn(name = "user_fk", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "role_fk", referencedColumnName = "id")
    )
    private Set<Role> roles = new HashSet<>();

    @OneToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "user")
    @Where(clause = "status = 'ACTIVE'")
    private Set<SkippitFile> photos = new HashSet<>();

    /**
     * Constructor
     *
     * @param id The user's id
     * @param roles The user's roles
     * @param email The user's email
     * @param password The user's password hashed
     * @param userDetails The user's details
     */
    public User(Long id, Set<Role> roles, String email, String password, UserDetails userDetails) {
        this.id = id;
        this.roles = roles;
        this.credentials.setEmail(email);
        this.credentials.setPassword(password);
        this.passwordLastChanged = LocalDate.now();
        this.userDetails = userDetails;
    }

    public String getName() {
        if ( !StringUtils.isEmpty(userDetails.getFirstName()) && !StringUtils.isEmpty(userDetails.getLastName()) ) {
            return userDetails.getFirstName() + " " + userDetails.getLastName().charAt(0) + ".";
        }
        else if ( !StringUtils.isEmpty(userDetails.getFirstName()) ) {
            return userDetails.getFirstName();
        }
        else {
            return this.credentials.getEmail();
        }
    }

    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles
                .stream()
                .map(Role::getPermissions)
                .flatMap(Set::stream)
                .map(PermissionEnum::toString)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
    }
}
