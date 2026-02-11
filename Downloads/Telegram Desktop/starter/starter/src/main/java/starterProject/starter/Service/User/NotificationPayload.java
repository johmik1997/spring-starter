package starterProject.starter.Service.User;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class NotificationPayload {
    // Getters and setters
    private String userUuid;
    private String message;
    private String questionUuid;


    public NotificationPayload() {
    }

    public NotificationPayload(String userUuid, String message,String questionUuid) {
        this.userUuid = userUuid;
        this.message = message;
        this.questionUuid=questionUuid;
    }

}
