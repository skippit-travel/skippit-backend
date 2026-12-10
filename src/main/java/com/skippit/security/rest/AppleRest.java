package com.skippit.security.rest;

import com.skippit.config.SkippitProperties;
import com.skippit.security.model.AppleDto;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.service.IdTokenVerifier;
import com.skippit.security.service.SocialAuthService;
import com.skippit.security.service.SocialAuthService.Profile;
import com.skippit.user.AuthProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/authentication/apple")
public class AppleRest {
    private final SocialAuthService socialAuthService;
    private final IdTokenVerifier idTokenVerifier;

    public AppleRest(SocialAuthService socialAuthService, SkippitProperties skippitProperties) {
        this.socialAuthService = socialAuthService;
        var apple = skippitProperties.getSecurity().getProvider().getApple();
        this.idTokenVerifier = new IdTokenVerifier(apple.getJwksUri(), List.of(apple.getIssuer()), apple.getAudiences());
    }

    @PostMapping("/id-token")
    public ResponseEntity<AuthenticationResponse> idToken(@Valid @RequestBody AppleDto dto, HttpServletRequest request, HttpServletResponse response) {
        Optional<Profile> profile = idTokenVerifier.verify(dto.getIdToken()).map(jwt -> new Profile(
                jwt.getSubject(),
                jwt.getClaimAsString("email"),
                IdTokenVerifier.isTrue(jwt.getClaim("email_verified")),
                dto.getFirstName(),
                dto.getLastName()
        ));
        return socialAuthService.login(AuthProvider.APPLE, profile, dto.getRoles(), request, response);
    }
}
