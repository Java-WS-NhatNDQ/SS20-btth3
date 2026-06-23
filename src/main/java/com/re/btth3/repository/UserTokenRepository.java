package com.re.btth3.repository;

import com.re.btth3.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByRefreshToken(String refreshToken);

    List<UserToken> findByUserIdAndIsRevokedFalseAndIsExpiredFalse(Long userId);

    boolean existsByUserIdAndIsRevokedFalseAndIsExpiredFalse(Long userId);
}
