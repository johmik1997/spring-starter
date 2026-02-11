package starterProject.starter.Service.User;

import jakarta.validation.constraints.Size;
import starterProject.starter.Entity.Notification.NotificationEntity;

import java.util.List;

public interface NotificationService {
    NotificationEntity createNotification(String userUuid, String message, @Size String questionUuid);
    List<NotificationEntity> getUserNotifications(String userUuid);
    void markAsRead(long notificationId);
    void markAllAsRead(String userUuid);
}
