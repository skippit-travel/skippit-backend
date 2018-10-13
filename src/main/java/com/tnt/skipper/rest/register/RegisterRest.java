package com.tnt.skipper.rest.register;

import com.tnt.skipper.dto.register.RegisterDto;
import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.email.EmailTemplateService;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.service.register.RegisterService;
import com.tnt.skipper.service.user.UserService;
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
@RequestMapping(value = "${skipper.rest.oauth-url}")
public class RegisterRest {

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
    @PostMapping(value = "/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterDto dto) {

        // Lookup user in database by e-mail
        User userExists = userService.findByEmail(dto.getEmail());
        if ( userExists != null ) {
            ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMsgService.getError("error.register.email-conflict")));
            return new ResponseEntity(veDto, HttpStatus.CONFLICT);
        }

        // Create new User
        User user = registerService.createNativeUser(dto);

        // Send confirmation email
        emailTemplateService.sendRegisterConfirmationEmail(user.getEmail(), user.getConfirmationToken());

        // Create rest response
        return new ResponseEntity(HttpStatus.CREATED);
    }
}
