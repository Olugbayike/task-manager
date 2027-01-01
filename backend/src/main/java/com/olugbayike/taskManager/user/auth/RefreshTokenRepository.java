package com.olugbayike.taskManager.user.auth;

import com.olugbayike.taskManager.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long>
{
    public Optional<RefreshToken> findByTokenHash(String tokenHash);

    public List<RefreshToken> findByUser(User user);
}
