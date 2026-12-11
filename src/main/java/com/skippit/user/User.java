package com.skippit.user;

import com.skippit.common.BaseModel;
import com.skippit.common.Status;
import com.skippit.email.Recipient;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_user",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
    },
    indexes = {
        @Index(columnList = "id", name = "user_id_idx"),
        @Index(columnList = "user_details_fk", name = "user_login_user_details_fk_idx")
})
public class User extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Column(name = "password_last_changed")
    private LocalDate passwordLastChanged;

    @Column(name = "confirmation_token")
    private String confirmationToken;

    @Column(name = "confirmed_email")
    private String confirmedEmail;

    @Column(name = "forgot_password_token")
    private String forgotPasswordToken;

    @Column(name = "forgot_password_token_expires_at")
    private ZonedDateTime forgotPasswordTokenExpiresAt;

    @Column(name = "last_login")
    protected ZonedDateTime lastLogin;

    @Column(name = "locale")
    private String locale;

    @Embedded
    private Credentials credentials = new Credentials();

    @ManyToOne(cascade = { CascadeType.REMOVE }, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_details_fk")
    @ToString.Exclude
    private UserDetails userDetails;

    @ManyToMany(cascade = CascadeType.DETACH)
    @JoinTable(
            name = "skp_user_role_assoc",
            joinColumns = @JoinColumn(name = "user_fk", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "role_fk", referencedColumnName = "id")
    )
    @ToString.Exclude
    private Set<Role> roles = new HashSet<>();

    public boolean isNotActive() {
        return (
            Status.DISABLED.equals(this.status) ||
            Status.DELETED.equals(this.status)
        );
    }

    public Optional<Recipient> findRecipient() {
        return credentials.findContactEmail().map(email -> Recipient.of(email, locale));
    }

    public String getName() {
        return getName(false);
    }

    public String getName(boolean getFullName) {
        if ( StringUtils.hasText(userDetails.getFirstName()) && StringUtils.hasText(userDetails.getLastName()) ) {
            String lastName = getFullName
                    ? userDetails.getLastName()
                    : userDetails.getLastName().charAt(0) + ".";
            return userDetails.getFirstName() + " " + lastName;
        }
        else if ( StringUtils.hasText(userDetails.getFirstName()) ) {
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
