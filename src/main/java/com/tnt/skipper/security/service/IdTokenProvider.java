package com.tnt.skipper.security.service;

import com.tnt.skipper.security.model.jwt.IdToken;
import com.tnt.skipper.security.utils.TransformIdToken;
import com.tnt.skipper.model.product.crew.assoc.UserCrewAssoc;
import com.tnt.skipper.repository.product.crew.assoc.UserCrewAssocRepository;
import com.tnt.skipper.repository.user.UserRepository;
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
        return userRepository.findById(userId)
                .map(TransformIdToken::toIdToken)
                .map(idToken -> {
                    UserCrewAssoc assoc = userCrewAssocRepository.findByUserId(userId);
                    idToken.setAccountComplete(assoc != null);
                    return idToken;
                })
                .orElse(null);
    }
}
