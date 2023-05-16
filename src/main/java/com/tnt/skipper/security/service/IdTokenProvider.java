package com.tnt.skipper.security.service;

import com.tnt.skipper.security.model.jwt.IdToken;
import com.tnt.skipper.security.utils.TransformIdToken;
import com.tnt.skipper.model.account.assoc.UserAccountAssoc;
import com.tnt.skipper.repository.account.assoc.UserAccountAssocRepository;
import com.tnt.skipper.repository.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class IdTokenProvider {
    private final UserRepository userRepository;
    private final UserAccountAssocRepository userAccountAssocRepository;

    /**
     * Constructor
     *
     * @param userRepository UserRepository
     * @param userAccountAssocRepository UserAccountAssocRepository
     */
    @Autowired
    public IdTokenProvider(UserRepository userRepository, UserAccountAssocRepository userAccountAssocRepository) {
        this.userRepository = userRepository;
        this.userAccountAssocRepository = userAccountAssocRepository;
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
                    UserAccountAssoc assoc = userAccountAssocRepository.findByUserId(userId);
                    idToken.setAccountComplete(assoc != null);
                    return idToken;
                })
                .orElse(null);
    }
}
