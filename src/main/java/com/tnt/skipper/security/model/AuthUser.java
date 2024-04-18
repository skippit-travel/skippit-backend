package com.tnt.skipper.security.model;

import com.tnt.skipper.model.role.PermissionEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

/**
 *
 * AuthUser for Authentication Server
 *
 * @author TnT
 *
 */
@Builder
@AllArgsConstructor
public class AuthUser implements UserDetails {

	@Getter
	private final Long id;
	private final String username;
	private final String password;
	private final Collection<? extends GrantedAuthority> authorities;

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getUsername() {
		return username;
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

    /**
     * Does user have admin ADMIN_AUTHORITY
     *
     * @return Is the user admin
     */
    public boolean isAdmin() {
        return authorities
                .stream()
                .anyMatch(a -> a.getAuthority().equals(PermissionEnum.ADMIN_AUTHORITY.toString()));
    }

    /**
     * Does user have admin BUSINESS_AUTHORITY
     *
     * @return Is the user admin
     */
    public boolean isBusiness() {
        return authorities
                .stream()
                .anyMatch(a -> a.getAuthority().equals(PermissionEnum.BUSINESS_AUTHORITY.toString()));
    }
}
