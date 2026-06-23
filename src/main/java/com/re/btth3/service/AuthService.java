package com.re.btth3.service;

import com.re.btth3.dto.AuthResponse;
import com.re.btth3.dto.LoginRequest;
import com.re.btth3.dto.RefreshTokenRequest;
import com.re.btth3.entity.AppUser;
import com.re.btth3.entity.UserToken;
import com.re.btth3.repository.AppUserRepository;
import com.re.btth3.repository.UserTokenRepository;
import com.re.btth3.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtUtil jwtUtil,
                       AppUserRepository appUserRepository,
                       UserTokenRepository userTokenRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.appUserRepository = appUserRepository;
        this.userTokenRepository = userTokenRepository;
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        String username = authentication.getName();
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String accessToken = jwtUtil.generateAccessToken(username);
        String refreshToken = jwtUtil.generateRefreshToken(username);

        UserToken userToken = new UserToken(refreshToken, user,
                new Date(System.currentTimeMillis() + jwtUtil.getRefreshTokenExpiration()));
        userTokenRepository.save(userToken);

        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        String refreshTokenStr = request.getRefreshToken();

        if (!jwtUtil.isTokenValid(refreshTokenStr)) {
            throw new RuntimeException("Refresh token is invalid or expired");
        }

        UserToken userToken = userTokenRepository.findByRefreshToken(refreshTokenStr)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (userToken.isExpired() || userToken.isRevoked()) {
            throw new RuntimeException("Refresh token is expired or revoked");
        }

        String username = jwtUtil.extractUsername(refreshTokenStr);
        String newAccessToken = jwtUtil.generateAccessToken(username);

        return new AuthResponse(newAccessToken, refreshTokenStr);
    }

    @Transactional
    public void logout(String username) {
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<UserToken> activeTokens = userTokenRepository
                .findByUserIdAndIsRevokedFalseAndIsExpiredFalse(user.getId());

        activeTokens.forEach(token -> token.setRevoked(true));
        userTokenRepository.saveAll(activeTokens);
    }
}
