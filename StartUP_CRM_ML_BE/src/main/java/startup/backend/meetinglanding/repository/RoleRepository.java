package startup.backend.meetinglanding.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import startup.backend.meetinglanding.entity.Role;
import startup.backend.meetinglanding.enums.RoleName;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName roleName);
}
