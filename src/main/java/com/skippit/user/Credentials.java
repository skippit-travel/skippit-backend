package com.skippit.user;

import lombok.Data;
import org.springframework.util.StringUtils;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Data
@Embeddable
// Without explicit field access the Hibernate enhancer skips this class, because getUsername() has no matching field
@Access(AccessType.FIELD)
public class Credentials implements Serializable {
    @Column(name = "email")
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "facebook_id")
    private String facebookId;

    @Column(name = "facebook_email")
    private String facebookEmail;

    @Column(name = "twitter_id")
    private String twitterId;

    @Column(name = "twitter_email")
    private String twitterEmail;

    @Column(name = "google_id")
    private String googleId;

    @Column(name = "google_email")
    private String googleEmail;

    @Column(name = "apple_id")
    private String appleId;

    @Column(name = "apple_email")
    private String appleEmail;

    public boolean hasPassword() {
        return StringUtils.hasText(password) && !AuthUtils.SOCIAL_PASSWORD_SSO.equals(password);
    }

    public void setSocialId(String id, AuthProvider provider) {
        if (AuthProvider.FACEBOOK.equals(provider)) {
            this.facebookId = id;
        }
        else if (AuthProvider.TWITTER.equals(provider)) {
            this.twitterId = id;
        }
        else if (AuthProvider.GOOGLE.equals(provider)) {
            this.googleId = id;
        }
        else if (AuthProvider.APPLE.equals(provider)) {
            this.appleId = id;
        }
    }

    public void setSocialEmail(String email, AuthProvider provider) {
        if (AuthProvider.FACEBOOK.equals(provider)) {
            this.facebookEmail = email;
        }
        else if (AuthProvider.TWITTER.equals(provider)) {
            this.twitterEmail = email;
        }
        else if (AuthProvider.GOOGLE.equals(provider)) {
            this.googleEmail = email;
        }
        else if (AuthProvider.APPLE.equals(provider)) {
            this.appleEmail = email;
        }
    }

    public Optional<String> findContactEmail() {
        return Stream.of(email, facebookEmail, twitterEmail, googleEmail, appleEmail)
                .filter(StringUtils::hasText)
                .findFirst();
    }

    public String getUsername() {
        List<String> usernames = new ArrayList<>();
        if (StringUtils.hasText(email)) {
            usernames.add(email);
        }
        else {
            if (StringUtils.hasText(facebookEmail)) usernames.add(facebookEmail);
            if (StringUtils.hasText(twitterEmail)) usernames.add(twitterEmail);
            if (StringUtils.hasText(googleEmail)) usernames.add(googleEmail);
            if (StringUtils.hasText(appleEmail)) usernames.add(appleEmail);
        }
        return String.join(",", usernames);
    }
}
