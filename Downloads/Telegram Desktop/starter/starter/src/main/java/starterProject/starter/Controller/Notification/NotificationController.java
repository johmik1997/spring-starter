package starterProject.starter.Controller.Notification;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import starterProject.starter.Entity.Notification.NotificationEntity;
import starterProject.starter.Service.User.NotificationService;
import starterProject.starter.Service.User.NotificationServices;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationServices notificationServices;

    @GetMapping("/{userUuid}")
    public ResponseEntity<List<NotificationEntity>> getUserNotifications(@PathVariable String userUuid) {
        return ResponseEntity.ok(notificationService.getUserNotifications(userUuid));
    }

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    // You can call this method whenever you want to push a notification
//    @PostMapping("/notify")
//    public void sendNotification(@RequestBody String message) {
//        messagingTemplate.convertAndSend("/topic/notifications", message);
//    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<?> markNotificationAsRead(@PathVariable long notificationId) {
        notificationService.markAsRead(notificationId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/read-all/{userUuid}")
    public ResponseEntity<?> markAllNotificationsAsRead(@PathVariable String userUuid) {
        notificationService.markAllAsRead(userUuid);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/notify")
    public ResponseEntity<String> send(@RequestParam String userUuid, @RequestParam String message, @RequestParam String questionUuid) {
        notificationServices.sendNotification(userUuid, message, questionUuid);
        return ResponseEntity.ok("Notification sent");
    }
}