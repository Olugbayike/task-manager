package com.olugbayike.taskManager.user.auth;

import com.olugbayike.taskManager.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "refresh_token")
@ToString(exclude="user")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name="token_hash", nullable = false, unique = true)
    private String tokenHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, name="expire_date")
    private Instant expiryDate;

    @Column(name = "revoked")
    private boolean revoked;

    @Column(nullable = false, name = "created_at")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
//        this.expiryDate = this.createdAt.plus(3, ChronoUnit.MONTHS);
    }

    public RefreshToken(String tokenHash, User user, boolean revoked, Instant expiryDate) {
        this.tokenHash = tokenHash;
        this.user = user;
        this.revoked = revoked;
        this.expiryDate = expiryDate;
    }
}
