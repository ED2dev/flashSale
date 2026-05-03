package com.flashsale.system.security.service;

import com.flashsale.system.security.dto.AuthResponse;
import com.flashsale.system.security.dto.AuthResult;
import com.flashsale.system.security.dto.LoginRequest;
import com.flashsale.system.security.dto.RefreshRequest;
import com.flashsale.system.security.entity.RefreshTokenEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthResult login(LoginRequest req){
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        req.username(),
                        req.password()
                )
        );
        UserDetails user = userDetailsService
                .loadUserByUsername(req.username());

        String token = jwtService.generateToken(user);
        RefreshTokenEntity refreshToken = refreshTokenService.createRefreshToken(req.username());
        return new AuthResult(token, refreshToken.getToken());
    }

    public AuthResult refresh(RefreshRequest request) {
        // Check refresh token available
        RefreshTokenEntity refreshToken = refreshTokenService
                .verifyRefreshToken(request.refreshToken());

        // Get user from refresh token
        String email = refreshToken.getUser().getEmail();
        UserDetails user = userDetailsService.loadUserByUsername(email);

        // create new access token + rotate refresh token
        String newAccessToken = jwtService.generateToken(user);
        RefreshTokenEntity newRefreshToken = refreshTokenService.createRefreshToken(user.getUsername());

        return new AuthResult(newAccessToken, newRefreshToken.getToken());
    }

    public void logout(RefreshRequest request) {
        RefreshTokenEntity refreshToken = refreshTokenService
                .verifyRefreshToken(request.refreshToken());

        refreshTokenService.revokeAllUserTokens(
                refreshToken.getUser()
        );
    }
}
