package com.skippit.security.utils;

import com.skippit.security.model.jwt.IdToken;
import com.skippit.model.user.User;

public class TransformIdToken {
    private TransformIdToken() {}

    public static IdToken toIdToken(User user) {
        IdToken idToken = new IdToken();
        idToken.setId(user.getId());
        idToken.setName(user.getName());
        return idToken;
    }
}
