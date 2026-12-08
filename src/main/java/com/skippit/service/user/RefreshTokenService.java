package com.skippit.service.user;

import com.skippit.config.SkippitProperties;
import com.skippit.model.user.RefreshToken;
import com.skippit.repository.user.RefreshTokenRepository;
import com.skippit.repository.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(propagation=Propagation.REQUIRED)
public class RefreshTokenService {
    private final long refreshTokenValiditySeconds;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository,
                               SkippitProperties skippitProperties) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenValiditySeconds = skippitProperties.getSecurity().getAuthentication().getJwt().getRefreshTokenValidityInSeconds();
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
