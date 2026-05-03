package com.flashsale.system.security.controller;

import com.flashsale.system.security.dto.AuthResponse;
import com.flashsale.system.security.dto.AuthResult;
import com.flashsale.system.security.dto.LoginRequest;
import com.flashsale.system.security.dto.RefreshRequest;
import com.flashsale.system.security.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req, HttpServletResponse response){

        AuthResult auth = authService.login(req);

        addRefreshTokenCookie(response, auth.refreshToken());

        return ResponseEntity.ok(authService.login(req));
    }
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            HttpServletRequest req,
            HttpServletResponse response) {

        String refreshToken = extractRefreshTokenFromCookie(req);

        AuthResult auth = authService.refresh(new RefreshRequest(refreshToken));

        addRefreshTokenCookie(response, auth.refreshToken());

        return ResponseEntity.ok(new AuthResponse(auth.token()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest req,
            HttpServletResponse res) {
        String refreshToken = extractRefreshTokenFromCookie(req);
        authService.logout(new RefreshRequest(refreshToken));
        clearRefreshTokenCookie(res);
        return ResponseEntity.noContent().build();
    }
    /* ====== Private function ====== */
    private void addRefreshTokenCookie(
            HttpServletResponse response, String token ) {
        Cookie cookie = new Cookie("refreshToken: ", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/api/auth/refresh");
        cookie.setMaxAge(60 * 60 * 24 * 7);
        response.addCookie(cookie);
    }

    private String extractRefreshTokenFromCookie(
            HttpServletRequest req ) {
        return Arrays.stream(
                Optional.ofNullable(req.getCookies())
                    .orElse(new Cookie[0]))
                .filter(c -> c.getName().equals("refreshToken"))
                .map(Cookie::getValue)
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "Can not found Refresh token inside cookie"));
    }
    private void clearRefreshTokenCookie(HttpServletResponse response){
        Cookie cookie = new Cookie("refreshToken: ", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/api/auth/refresh");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}
