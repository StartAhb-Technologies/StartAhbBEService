package startup.backend.meetinglanding.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import startup.backend.meetinglanding.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByMobileNo(String mobile_no);

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByMobileNo(String mobile_no);
}
