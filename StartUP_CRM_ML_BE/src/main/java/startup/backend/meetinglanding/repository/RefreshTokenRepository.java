package startup.backend.meetinglanding.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import startup.backend.meetinglanding.entity.RefreshToken;
import startup.backend.meetinglanding.entity.User;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByUserId(Long userId);

    Optional<RefreshToken> findByUser(User user);

    Optional<RefreshToken> findByToken(String token);
    void deleteByUserId(Long userId);
}
