package com.tnt.skipper.model.user;

import com.tnt.skipper.model.BaseModel;
import org.springframework.security.core.GrantedAuthority;

import javax.persistence.*;
import java.util.Collection;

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
@SequenceGenerator(name = "SEQ_STORE", sequenceName = "skpr_user_id_seq", allocationSize = 1)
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

    //
    // Overrides from UserDetails
    //
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return null;
    }

    @Override
    public boolean isAccountNonExpired() {
        return false;
    }

    @Override
    public boolean isAccountNonLocked() {
        return false;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return false;
    }

    @Override
    public boolean isEnabled() {
        return false;
    }
}
