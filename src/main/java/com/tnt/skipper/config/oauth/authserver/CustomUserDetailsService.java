//package com.tnt.skipper.config.oauth.authserver;
//
//import com.tnt.skipper.service.user.UserService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Primary;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Propagation;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.Optional;
//
////@Primary
////@Service
////@Transactional(propagation= Propagation.REQUIRED)
//public class CustomUserDetailsService implements UserDetailsService {
//
//	private final UserService userService;
//
//	/**
//	 * Constructor
//	 *
//	 * @param userService UserService
//	 */
//	@Autowired
//	public CustomUserDetailsService(UserService userService) {
//		this.userService = userService;
//	}
//
//	@Override
//	public UserDetails loadUserByUsername(String username) {
//
//		Optional<AuthUser> user = userService
//				.findByEmail(username)
//				.map(u -> new AuthUser(
//						u.getId(),
//						u.getName(),
//						u.getCredentials().getEmail(),
//						u.getCredentials().getPassword(),
//						u.getAuthorities()
//				));
//
//		if ( user.isPresent() ) {
//			return user.get();
//		}
//
//		throw new UsernameNotFoundException("User with email: " + username + " not found!");
//	}
//}
