package com.skippit.user;

import com.skippit.security.model.AuthUser;

public class TransformUser {
    private TransformUser() {}

    public static User get(Long id) {
        var user = new User();
        user.setId(id);
        return user;
    }

    public static User authToUser(AuthUser authUser) {
        if ( authUser == null ) return null;
        User user = new User();
        user.setId(authUser.getId());
        return user;
    }
}
