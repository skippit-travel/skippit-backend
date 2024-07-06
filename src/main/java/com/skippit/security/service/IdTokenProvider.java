package com.skippit.security.service;

import com.skippit.security.model.jwt.IdToken;
import com.skippit.security.utils.TransformIdToken;
import com.skippit.repository.product.crew.assoc.UserCrewAssocRepository;
import com.skippit.repository.user.UserRepository;
import com.skippit.utils.ListUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class IdTokenProvider {
    private final UserRepository userRepository;
    private final UserCrewAssocRepository userCrewAssocRepository;

    /**
     * Constructor
     *
     * @param userRepository UserRepository
     * @param userCrewAssocRepository UserCrewAssocRepository
     */
    @Autowired
    public IdTokenProvider(UserRepository userRepository, UserCrewAssocRepository userCrewAssocRepository) {
        this.userRepository = userRepository;
        this.userCrewAssocRepository = userCrewAssocRepository;
    }

    /**
     * Create IdToken from AuthUser
     *
     * @param userId Long
     * @return IdToken
     */
    public IdToken createToken(Long userId) {
        boolean hasListings = ListUtils.isEmpty(userCrewAssocRepository.findAllByUserId(userId));
        return userRepository.findById(userId)
                .map(TransformIdToken::toIdToken)
                .map(idToken -> {
                    idToken.setAccountComplete(hasListings);
                    return idToken;
                })
                .orElse(null);
    }
}
