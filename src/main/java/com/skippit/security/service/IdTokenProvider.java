package com.skippit.security.service;

import com.skippit.repository.product.skipper.SkipperRepository;
import com.skippit.repository.user.UserRepository;
import com.skippit.security.model.jwt.IdToken;
import com.skippit.security.utils.TransformIdToken;
import org.springframework.stereotype.Service;

@Service
public class IdTokenProvider {
    private final UserRepository userRepository;
    private final SkipperRepository skipperRepository;

    public IdTokenProvider(UserRepository userRepository, SkipperRepository skipperRepository) {
        this.userRepository = userRepository;
        this.skipperRepository = skipperRepository;
    }

    public IdToken createToken(Long userId) {
        boolean hasListings = skipperRepository.countByUserId(userId) > 0;
        return userRepository.findById(userId)
                .map(TransformIdToken::toIdToken)
                .map(idToken -> {
                    idToken.setAccountComplete(hasListings);
                    return idToken;
                })
                .orElse(null);
    }
}
