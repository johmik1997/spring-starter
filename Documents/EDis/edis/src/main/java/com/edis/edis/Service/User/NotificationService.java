package com.edis.edis.Service.User;

import com.edis.edis.Entity.Notification.NotificationEntity;
import jakarta.validation.constraints.Size;

import java.util.List;

public interface NotificationService {
    NotificationEntity createNotification(String userUuid, String message, @Size String questionUuid);
    List<NotificationEntity> getUserNotifications(String userUuid);
    void markAsRead(long notificationId);
    void markAllAsRead(String userUuid);
}
