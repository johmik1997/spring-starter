package starterProject.starter.ServiceImpl.NotificationImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import starterProject.starter.Entity.Notification.NotificationEntity;
import starterProject.starter.Repository.NotificationRepository;
import starterProject.starter.Service.User.NotificationService;
import starterProject.starter.exception.ResourceNotFoundException;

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
