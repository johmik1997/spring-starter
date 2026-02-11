package starterProject.starter.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import starterProject.starter.Entity.Notification.NotificationEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<NotificationEntity, UUID> {
    List<NotificationEntity> findByUserUuidOrderByCreatedAtDesc(String userUuid);

    Optional<Object> findById(long notificationId);
}

