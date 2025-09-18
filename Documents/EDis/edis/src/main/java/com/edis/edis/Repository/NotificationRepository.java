package com.edis.edis.Repository;

import com.edis.edis.Entity.Notification.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<NotificationEntity, UUID> {
    List<NotificationEntity> findByUserUuidOrderByCreatedAtDesc(String userUuid);

    Optional<Object> findById(long notificationId);
}

