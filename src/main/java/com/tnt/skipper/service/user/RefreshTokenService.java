package com.tnt.skipper.service.user;

import com.tnt.skipper.model.user.RefreshToken;
import com.tnt.skipper.repository.user.RefreshTokenRepository;
import com.tnt.skipper.repository.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service(RefreshTokenService.SPRING_KEY)
@Transactional(propagation=Propagation.REQUIRED)
public class RefreshTokenService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.user.RefreshTokenService";

    @Value("${skippit.security.authentication.jwt.refresh-token-validity-in-seconds}")
    private Long refreshTokenValiditySeconds;

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * Constructor
     *
     * @param userRepository UserRepository
     * @param refreshTokenRepository RefreshTokenRepository
     */
    @Autowired
    public RefreshTokenService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    public RefreshToken createRefreshToken(Long userId) {
        return userRepository.findById(userId)
            .map(user -> RefreshToken.builder()
                .user(user)
                .expiration(Instant.now().plusMillis(refreshTokenValiditySeconds * 1000))
                .token(UUID.randomUUID().toString())
                .build()
            )
            .map(refreshTokenRepository::save)
            .orElse(null);
    }

    public boolean validate(RefreshToken token) {
        if (token.getExpiration().compareTo(Instant.now()) >= 0) {
            return true;
        }
        refreshTokenRepository.delete(token);
        return false;
    }

    public int deleteByToken(String token) {
        return refreshTokenRepository.deleteByToken(token);
    }

    public int deleteByUserId(Long userId) {
        return userRepository.findById(userId)
                .map(refreshTokenRepository::deleteByUser)
                .orElse(0);
    }
}