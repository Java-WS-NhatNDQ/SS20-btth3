package com.re.btth3.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "user_token")
public class UserToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "refresh_token", nullable = false, length = 500)
    private String refreshToken;

    @Column(name = "is_revoked", nullable = false)
    private boolean isRevoked;

    @Column(name = "is_expired", nullable = false)
    private boolean isExpired;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(nullable = false)
    private Date expiresAt;

    public UserToken() {}

    public UserToken(String refreshToken, AppUser user, Date expiresAt) {
        this.refreshToken = refreshToken;
        this.user = user;
        this.expiresAt = expiresAt;
        this.isRevoked = false;
        this.isExpired = false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
    public boolean isRevoked() { return isRevoked; }
    public void setRevoked(boolean revoked) { isRevoked = revoked; }
    public boolean isExpired() { return isExpired; }
    public void setExpired(boolean expired) { isExpired = expired; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public Date getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Date expiresAt) { this.expiresAt = expiresAt; }
}
