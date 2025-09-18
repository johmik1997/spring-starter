package com.edis.edis.ServiceImpl.NotificationImpl;

import com.edis.edis.Entity.Notification.NotificationEntity;
import com.edis.edis.Repository.NotificationRepository;
import com.edis.edis.Service.User.NotificationService;
import com.edis.edis.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    public NotificationEntity createNotification(String userUuid, String message, String questionUuid) {
        return notificationRepository.save(NotificationEntity.builder()
                .userUuid(userUuid)
                .questionUuid(questionUuid)
                .message(message)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build());

    }

    @Override
    public List<NotificationEntity> getUserNotifications(String userUuid) {
        return notificationRepository.findByUserUuidOrderByCreatedAtDesc(userUuid);
    }

    @Override
    public void markAsRead(long notificationId) {
        NotificationEntity notification = (NotificationEntity) notificationRepository.findById(notificationId)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found with UUID: "));

        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Override
    public void markAllAsRead(String userUuid) {
        List<NotificationEntity> notifications = notificationRepository.findByUserUuidOrderByCreatedAtDesc(userUuid);
        for (NotificationEntity notification : notifications) {
            notification.setRead(true);
        }
        notificationRepository.saveAll(notifications);
    }
}
