package com.tnt.skipper.model.user;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.role.Role;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.hibernate.annotations.WhereJoinTable;
import org.springframework.security.core.GrantedAuthority;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;

/**
 *
 * @author TnT
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Entity
@Table(name = "skpr_user",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
    },
    indexes = {
        @Index(columnList = "id", name = "skpr_user_id_idx"),
        @Index(columnList = "user_details_fk", name = "skpr_user_login_user_details_fk_idx")
})
@GenericGenerator(
    name = "SEQ_STORE",
    strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
    parameters = {
        @Parameter(name = "sequence_name", value = "skpr_user_id_seq"),
        @Parameter(name = "initial_value", value = "1"),
        @Parameter(name = "increment_size", value = "1")
    }
)
public class User extends BaseModel implements org.springframework.security.core.userdetails.UserDetails {

    @Column(name = "email")
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "password_last_changed")
    private LocalDate passwordLastChanged;

    @Column(name = "confirmation_token")
    private String confirmationToken;

    @ManyToOne(cascade = {CascadeType.REMOVE})
    @JoinColumn(name = "user_details_fk")
    private UserDetails userDetails;

    @Enumerated(EnumType.STRING)
    @Column(name = "social_provider")
    private SocialProvider socialProvider;

    @ManyToMany(cascade = CascadeType.DETACH)
    @JoinTable(
            name = "skpr_user_role_assoc",
            joinColumns = @JoinColumn(name = "user_fk", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "role_fk", referencedColumnName = "id"))
    @WhereJoinTable(clause = "status = 'ACTIVE'")
    private Set<Role> roles;

    @Transient
    private Collection<GrantedAuthority> authorities;

    /**
     * Constructor
     *
     * @param id The user's id
     * @param email The user's email
     * @param password The user's password hashed
     * @param passwordLastChanged The last time user changed their password
     * @param userDetails The user's details
     */
    public User(Long id, String email, String password, LocalDate passwordLastChanged, UserDetails userDetails) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.passwordLastChanged = passwordLastChanged;
        this.userDetails = userDetails;
    }

    //
    // Overrides from UserDetails
    //
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
