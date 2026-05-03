package com.flashsale.system.security.service;

import com.flashsale.system.security.entity.RefreshTokenEntity;
import com.flashsale.system.security.repository.RefreshTokenRepository;
import com.flashsale.system.users.enity.UserEntity;
import com.flashsale.system.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepo;
    private final UserRepository userRepo;

    @Value("${jwt.refresh-expiration}")
    private Long refreshExpiration;

    //Create new refresh token and save db
    public RefreshTokenEntity createRefreshToken(String email) {
        UserEntity user = userRepo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + email
                ));

        // Xoá token cũ của user trước khi tạo mới
        refreshTokenRepo.deleteByUser(user);

        RefreshTokenEntity refreshToken = RefreshTokenEntity.builder()
                .token(UUID.randomUUID().toString())  // random string, not JWT
                .user(user)
                .expiresAt(LocalDateTime.now()
                        .plusSeconds(refreshExpiration / 1000))
                .revoked(false)
                .build();
        return refreshTokenRepo.save(refreshToken);
    }

    // Check token is available
    public RefreshTokenEntity verifyRefreshToken(String token) {
        RefreshTokenEntity refreshToken = refreshTokenRepo
                .findByToken(token)
                .orElseThrow(() -> new RuntimeException(
                        "Refresh token không tồn tại"
                ));
        if (!refreshToken.isValid()) {
            // Delete token unavailable from db
            refreshTokenRepo.delete(refreshToken);
            throw new RuntimeException("Refresh token đã hết hạn hoặc bị thu hồi");
        }
        return refreshToken;
    }

    // Delete all token from user - use: logout
    @Transactional
    public void revokeAllUserTokens(UserEntity user) {
        refreshTokenRepo.deleteByUser(user);
    }
}
