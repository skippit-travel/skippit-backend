package com.tnt.skipper.rest.register;

import com.tnt.skipper.dto.auth.RegisterDto;
import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.security.model.AuthenticationError;
import com.tnt.skipper.security.model.AuthenticationResponse;
import com.tnt.skipper.security.service.AuthenticationService;
import com.tnt.skipper.service.email.EmailFacade;
import com.tnt.skipper.service.register.RegisterService;
import com.tnt.skipper.service.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.authentication-url}/register")
public class RegisterRest {
    private final Logger logger = LoggerFactory.getLogger(RegisterRest.class);

    private final UserService userService;
    private final EmailFacade emailFacade;
    private final RegisterService registerService;
    private final AuthenticationService authenticationService;


    /**
     * Constructor
     *
     * @param userService UserService
     * @param emailFacade EmailFacade
     * @param registerService RegisterService
     * @param authenticationService AuthenticationService
     */
    public RegisterRest(
            UserService userService,
            EmailFacade emailFacade,
            RegisterService registerService,
            AuthenticationService authenticationService
    ) {
        this.userService = userService;
        this.emailFacade = emailFacade;
        this.registerService = registerService;
        this.authenticationService = authenticationService;
    }

    /**
     * Register to Skippit
     * @param dto RegisterDto
     * @return The register response
     */
    @PostMapping
    public ResponseEntity<AuthenticationResponse> register(@Valid @RequestBody RegisterDto dto, HttpServletResponse response) {
        logger.info("Register request from: {}", dto.getEmail());

        // Lookup user in database by e-mail
        Optional<User> userExists = userService.findByEmail(dto.getEmail());
        if ( userExists.isPresent() ) {
            logger.info("User: {} already registered", dto.getEmail());
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(AuthenticationError.of(AuthenticationError.Response.REGISTRATION_EMAIL_CONFLICT.name()));
        }

        // Create new User
        User user = registerService.createNativeUser(dto);
        logger.info("Create native user: {}, with id: {}", user.getCredentials().getEmail(), user.getId());

        // Create business account in case of Business role
        if (user.getRoles().stream().anyMatch(role -> Role.BUSINESS.equals(role.getCode()))) {
            var account = registerService.createAccountForUser(user.getId());
            logger.info("Create account: {}, for user user: {}", account.getId(), user.getId());
        }

        // Send confirmation email
        try {
            emailFacade.sendRegister(user.getCredentials().getEmail(), user.getUserDetails().getFirstName(), user.getConfirmationToken());
            logger.info("Register confirmation email sent to user: {}", user.getCredentials().getEmail());
        }
        catch (Exception e) {
            logger.error("Could not send email");
            e.printStackTrace();
        }

        // Log user after registration
        logger.info("User: {} logged in after registration", user.getCredentials().getEmail());
        ResponseEntity<AuthenticationResponse> res = authenticationService.nativeWebLogin(user, response);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(res.getBody());
    }
}
