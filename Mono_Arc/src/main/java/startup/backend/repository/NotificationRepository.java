package startup.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import startup.backend.entity.Notification;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long>   {
    List<Notification> findByReceiverId(Long receiverId);
}
