package com.skippit.security.service;

import com.skippit.repository.product.crew.CrewRepository;
import com.skippit.repository.user.UserRepository;
import com.skippit.security.model.jwt.IdToken;
import com.skippit.security.utils.TransformIdToken;
import org.springframework.stereotype.Service;

@Service
public class IdTokenProvider {
    private final UserRepository userRepository;
    private final CrewRepository crewRepository;

    public IdTokenProvider(UserRepository userRepository, CrewRepository crewRepository) {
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
