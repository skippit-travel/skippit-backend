package com.skippit.security.service;

import com.skippit.repository.product.skipper.SkipperRepository;
import com.skippit.repository.user.UserRepository;
import com.skippit.security.model.jwt.IdToken;
import com.skippit.security.utils.TransformIdToken;
import org.springframework.stereotype.Service;

@Service
public class IdTokenProvider {
    private final UserRepository userRepository;
    private final SkipperRepository crewRepository;

    public IdTokenProvider(UserRepository userRepository, SkipperRepository crewRepository) {
        this.userRepository = userRepository;
        this.crewRepository = crewRepository;
    }

    public IdToken createToken(Long userId) {
        boolean hasListings = crewRepository.countByUserId(userId) > 0;
        return userRepository.findById(userId)
                .map(TransformIdToken::toIdToken)
                .map(idToken -> {
                    idToken.setAccountComplete(hasListings);
                    return idToken;
                })
                .orElse(null);
    }
}
