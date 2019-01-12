package com.tnt.skipper.model.user;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.role.Role;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.hibernate.annotations.WhereJoinTable;
import org.springframework.security.core.GrantedAuthority;

import javax.persistence.*;
import java.util.Collection;
import java.util.Set;

/**
 *
 * @author TnT
 *
 */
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
     * Default Constructor
     */
    public User() {}

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmationToken() {
        return confirmationToken;
    }

    public void setConfirmationToken(String confirmationToken) {
        this.confirmationToken = confirmationToken;
    }

    public UserDetails getUserDetails() {
        return userDetails;
    }

    public void setUserDetails(UserDetails userDetails) {
        this.userDetails = userDetails;
    }

    public SocialProvider getSocialProvider() {
        return socialProvider;
    }

    public void setSocialProvider(SocialProvider socialProvider) {
        this.socialProvider = socialProvider;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public void setAuthorities(Collection<GrantedAuthority> authorities) {
        this.authorities = authorities;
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
