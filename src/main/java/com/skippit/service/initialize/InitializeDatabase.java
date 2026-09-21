package com.skippit.service.initialize;

import com.skippit.model.role.Role;
import com.skippit.model.user.User;
import com.skippit.model.user.UserDetails;
import com.skippit.service.role.RoleService;
import com.skippit.service.user.UserDetailsService;
import com.skippit.service.user.UserService;
import com.skippit.transform.TransformUser;
import com.skippit.transform.TransformUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

/**
 * Creates the development test accounts. Reference data comes from Flyway, including roles 1, 2 and 3.
 * The flag runs this on every start, so turn it off after the accounts exist.
 */
@Service
@Transactional(propagation= Propagation.REQUIRED)
@ConditionalOnProperty(prefix = "skippit", name = "initialize.database", havingValue = "true")
public class InitializeDatabase {

	private final RoleService roleService;
	private final UserService userService;
	private final UserDetailsService userDetailsService;

	@Autowired
	public InitializeDatabase(
			RoleService roleService,
			UserService userService,
			UserDetailsService userDetailsService
	) {
		this.roleService = roleService;
		this.userService = userService;
		this.userDetailsService = userDetailsService;

		this.initializeUsers();
	}

	private void initializeUsers() {
		var password = "{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2";

		Role admin = roleService.findOne(1L);
		Role business = roleService.findOne(2L);
		Role user = roleService.findOne(3L);

		UserDetails thanosAdminDetails = TransformUserDetails.get(1L, "Thanos", "Tourikas");
		UserDetails thanosBusinessDetails = TransformUserDetails.get(2L, "Thanos", "Tourikas");
		UserDetails thanosUserDetails = TransformUserDetails.get(3L, "Thanos", "Tourikas");

		UserDetails billAdminDetails = TransformUserDetails.get(4L, "Vasilis", "Kortsimelidis");
		UserDetails billBusinessDetails = TransformUserDetails.get(5L, "Vasilis", "Kortsimelidis");
		UserDetails billUserDetails = TransformUserDetails.get(6L, "Vasilis", "Kortsimelidis");

		User thanosAdmin = TransformUser.get(1L, new HashSet<>(Arrays.asList(user, admin)), "thanos.tourik@gmail.com", password, thanosAdminDetails);
		User thanosBusiness = TransformUser.get(2L, new HashSet<>(Arrays.asList(user, business)), "thanos.tourik+business@gmail.com", password, thanosBusinessDetails);
		User thanosUser = TransformUser.get(3L, Collections.singleton(user), "thanos.tourik+user@gmail.com", password, thanosUserDetails);

		User billAdmin = TransformUser.get(4L, new HashSet<>(Arrays.asList(user, admin)), "vaskort@gmail.com", password, billAdminDetails);
		User billBusiness = TransformUser.get(5L, new HashSet<>(Arrays.asList(user, business)), "vaskort+business@gmail.com", password, billBusinessDetails);
		User billUser = TransformUser.get(6L, Collections.singleton(user), "vaskort+user@gmail.com", password, billUserDetails);

		userDetailsService.save(Arrays.asList(
				thanosAdminDetails,
				thanosBusinessDetails,
				thanosUserDetails,
				billAdminDetails,
				billBusinessDetails,
				billUserDetails
		));
		userService.save(Arrays.asList(
				thanosAdmin,
				thanosBusiness,
				thanosUser,
				billAdmin,
				billBusiness,
				billUser
		));
	}
}
