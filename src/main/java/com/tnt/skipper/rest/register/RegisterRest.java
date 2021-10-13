package com.tnt.skipper.rest.register;

import com.tnt.skipper.dto.auth.RegisterDto;
import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.auth.LoginService;
import com.tnt.skipper.service.email.EmailFacade;
import com.tnt.skipper.service.message.ErrorService;
import com.tnt.skipper.service.register.RegisterService;
import com.tnt.skipper.service.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Collections;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.oauth-url}/register")
public class RegisterRest {
    private final Logger logger = LoggerFactory.getLogger(RegisterRest.class);

    private final UserService userService;
    private final LoginService loginService;
    private final RegisterService registerService;
    private final ErrorService errorMsgService;
    private final EmailFacade emailFacade;

    /**
     * Constructor
     *
     * @param userService UserService
     * @param loginService LoginService
     * @param registerService RegisterService
     * @param errorMsgService ErrorMessageService
     * @param emailFacade EmailTemplateService
     */
    public RegisterRest(
            UserService userService,
            LoginService loginService,
            RegisterService registerService,
            ErrorService errorMsgService,
            EmailFacade emailFacade
    ) {
        this.userService = userService;
        this.loginService = loginService;
        this.registerService = registerService;
        this.errorMsgService = errorMsgService;
        this.emailFacade = emailFacade;
    }

    /**
     * Register to Skippit
     * @param dto RegisterDto
     * @return The register response
     */
    @PostMapping
    public ResponseEntity<Object> register(@Valid @RequestBody RegisterDto dto, HttpServletResponse response) {
        logger.info("Register request from: {}", dto.getEmail());

        // Lookup user in database by e-mail
        Optional<User> userExists = userService.findByEmail(dto.getEmail());
        if ( userExists.isPresent() ) {
            logger.info("User: {} already registered", dto.getEmail());
            ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMsgService.getError("error.register.email-conflict")));
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(veDto);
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
        OAuth2AccessToken jwtToken = loginService.nativeWebLogin(user, response);
        logger.info("User: {} logged in after registration with jwt: {}", user.getCredentials().getEmail(), jwtToken);

        // Create rest response
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(jwtToken);
    }
}
