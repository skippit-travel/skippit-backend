package com.tnt.skipper.config.oauth.authserver;

import lombok.AllArgsConstructor;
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
@AllArgsConstructor
public class AuthUser implements UserDetails {

	@Getter
	private final Long id;
	private final String username;
	private final String password;
	private final Collection<? extends GrantedAuthority> authorities;

//	public AuthUser(Long id, String username, String password, Collection<GrantedAuthority> authorities) {
//		this.id = id;
//		this.username = username;
//		this.password = password;
//		this.authorities = authorities;
//	}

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
}
