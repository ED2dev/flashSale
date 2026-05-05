package com.flashsale.system.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {
    // 401 — sai username/password
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException ex,
            HttpServletRequest request) {
        return ResponseEntity.status(401).body(new ErrorResponse(
                401,
                "Unauthorized",
                "Email hoặc mật khẩu không đúng",
                request.getRequestURI(),
                LocalDateTime.now()
        ));
    }

    // 401 — token hết hạn
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handleExpiredJwt(
            ExpiredJwtException ex,
            HttpServletRequest request) {
        return ResponseEntity.status(401).body(new ErrorResponse(
                401,
                "Unauthorized",
                "Token đã hết hạn",
                request.getRequestURI(),
                LocalDateTime.now()
        ));
    }

    // 401 — token không hợp lệ
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ErrorResponse> handleJwtException(
            JwtException ex,
            HttpServletRequest request) {
        return ResponseEntity.status(401).body(new ErrorResponse(
                401,
                "Unauthorized",
                "Token không hợp lệ",
                request.getRequestURI(),
                LocalDateTime.now()
        ));
    }

    // 403 — không có quyền
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request) {
        return ResponseEntity.status(403).body(new ErrorResponse(
                403,
                "Forbidden",
                "Bạn không có quyền truy cập",
                request.getRequestURI(),
                LocalDateTime.now()
        ));
    }

    // 404 — không tìm thấy
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            UsernameNotFoundException ex,
            HttpServletRequest request) {
        return ResponseEntity.status(404).body(new ErrorResponse(
                404,
                "Not Found",
                ex.getMessage(),
                request.getRequestURI(),
                LocalDateTime.now()
        ));
    }

    // 500 — lỗi không xác định
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(
            Exception ex,
            HttpServletRequest request) {
        ex.printStackTrace();
        return ResponseEntity.status(500).body(new ErrorResponse(
                500,
                "Internal Server Error",
                "Đã có lỗi xảy ra, vui lòng thử lại",
                request.getRequestURI(),
                LocalDateTime.now()
        ));
    }
}
