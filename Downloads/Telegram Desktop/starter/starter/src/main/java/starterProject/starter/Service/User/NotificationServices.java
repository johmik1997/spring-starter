package starterProject.starter.Service.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Component
public class NotificationServices {

    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public NotificationServices(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendNotification(String userUuid, String message,String questionUuid) {
        NotificationPayload payload = new NotificationPayload(userUuid, message,questionUuid);
        messagingTemplate.convertAndSend("/topic/notifications", payload);
    }
}

