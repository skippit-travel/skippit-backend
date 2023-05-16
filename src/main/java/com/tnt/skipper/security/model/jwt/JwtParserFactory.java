package com.tnt.skipper.security.model.jwt;

import com.tnt.skipper.config.SkippitProperties;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.security.Key;

@Service(JwtParserFactory.SPRING_KEY)
public class JwtParserFactory {
    public static final String SPRING_KEY = "com.tnt.skipper.security.jwt.JwtParserFactory";
    private final Logger logger = LoggerFactory.getLogger(JwtParserFactory.class);

    private static Key signingKey;
    private static JwtParser jwtParser;

    @Autowired
    private JwtParserFactory(SkippitProperties skippitProperties) {

        String base64Secret = skippitProperties.getSecurity().getAuthentication().getJwt().getBase64Secret();
        if (ObjectUtils.isEmpty(base64Secret)) {
            throw new SecurityException("No base 64 secret has been set. Check property base64-secret");
        }

        logger.debug("Using a Base64-encoded JWT secret key");
        byte[] keyBytes = Decoders.BASE64.decode(base64Secret);

        signingKey = Keys.hmacShaKeyFor(keyBytes);
        jwtParser = Jwts.parserBuilder().setSigningKey(signingKey).build();
    }

    /**
     * Get an instance of JwtParser
     *
     * @return JwtParser
     */
    public static JwtParser get() {
        return jwtParser;
    }

    /**
     * Get the signing key
     *
     * @return Key
     */
    public static Key getSigningKey() {
        return signingKey;
    }
}
