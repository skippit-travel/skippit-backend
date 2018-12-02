package com.tnt.skipper.rest.register;

import com.tnt.skipper.dto.register.RegisterDto;
import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.email.EmailTemplateService;
import com.tnt.skipper.service.message.ErrorMessageService;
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

import javax.validation.Valid;
import java.util.Collections;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.oauth-url}/register")
public class RegisterRest {

    private Logger logger = LoggerFactory.getLogger(RegisterRest.class);

    private UserService userService;
    private RegisterService registerService;
    private ErrorMessageService errorMsgService;
    private EmailTemplateService emailTemplateService;


    /**
     * Constructor
     *
     * @param userService
     * @param registerService
     * @param emailTemplateService
     */
    public RegisterRest(
            UserService userService,
            RegisterService registerService,
            ErrorMessageService errorMsgService,
            EmailTemplateService emailTemplateService) {
        this.userService = userService;
        this.registerService = registerService;
        this.errorMsgService = errorMsgService;
        this.emailTemplateService = emailTemplateService;
    }

    /**
     *
     * @param dto
     * @return
     */
    @PostMapping
    public ResponseEntity<?> register(@Valid @RequestBody RegisterDto dto) {
        logger.info("Register request from: " + dto.getEmail());

        // Lookup user in database by e-mail
        User userExists = userService.findByEmail(dto.getEmail());
        if ( userExists != null ) {
            logger.info("User: " + dto.getEmail() + " already registered");
            ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMsgService.getError("error.register.email-conflict")));
            return new ResponseEntity(veDto, HttpStatus.CONFLICT);
        }

        // Create new User
        User user = registerService.createNativeUser(dto);
        logger.info("Create native user: " + user.getEmail() + " with id: " + user.getId());

        // Send confirmation email
        try {
            emailTemplateService.sendRegisterConfirmationEmail(user.getEmail(), user.getConfirmationToken());
            logger.info("Register confirmation email sent to user: " + user.getEmail());
        }
        catch (Exception e) {
            logger.error("Could not send email");
            e.printStackTrace();
        }

        // Create rest response
        return new ResponseEntity(user.getId(), HttpStatus.CREATED);
    }
}
