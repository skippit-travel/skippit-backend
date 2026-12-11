package com.skippit.security.rest;

import com.skippit.email.EmailFacade;
import com.skippit.email.Recipient;
import com.skippit.security.model.AuthenticationError;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.model.RateLimit;
import com.skippit.security.service.AuthenticationService;
import com.skippit.security.service.RateLimiter;
import com.skippit.user.RegisterDto;
import com.skippit.user.RegisterService;
import com.skippit.user.User;
import com.skippit.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Optional;

@RestController
@RequestMapping(value = "/authentication/register")
public class RegisterRest {
    private final Logger logger = LoggerFactory.getLogger(RegisterRest.class);

    private final UserService userService;
    private final EmailFacade emailFacade;
    private final RegisterService registerService;
    private final AuthenticationService authenticationService;
    private final RateLimiter rateLimiter;

    public RegisterRest(
            UserService userService,
            EmailFacade emailFacade,
            RegisterService registerService,
            AuthenticationService authenticationService,
            RateLimiter rateLimiter
    ) {
        this.userService = userService;
        this.emailFacade = emailFacade;
        this.registerService = registerService;
        this.authenticationService = authenticationService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping
    public ResponseEntity<AuthenticationResponse> register(@Valid @RequestBody RegisterDto dto, HttpServletRequest request, HttpServletResponse response) {
        rateLimiter.checkAddress(RateLimit.REGISTRATIONS_PER_ADDRESS, request);
        logger.info("Register request from: {}", dto.getEmail());

        Optional<User> userExists = userService.findByEmail(dto.getEmail());
        if ( userExists.isPresent() ) {
            logger.info("User: {} already registered", dto.getEmail());
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(AuthenticationError.of(AuthenticationError.Response.REGISTRATION_EMAIL_CONFLICT.name()));
        }

        User user = registerService.createNativeUser(dto);
        logger.info("Create native user: {}, with id: {}", user.getCredentials().getEmail(), user.getId());

        try {
            emailFacade.sendRegister(Recipient.of(user.getCredentials().getEmail(), user.getLocale()), user.getUserDetails().getFirstName(), user.getConfirmationToken());
            logger.info("Register confirmation email sent to user: {}", user.getCredentials().getEmail());
        }
        catch (Exception e) {
            logger.error("Could not send email");
            e.printStackTrace();
        }

        logger.info("User: {} logged in after registration", user.getCredentials().getEmail());
        ResponseEntity<AuthenticationResponse> res = authenticationService.nativeWebLogin(user.getId(), request, response);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(res.getBody());
    }
}
