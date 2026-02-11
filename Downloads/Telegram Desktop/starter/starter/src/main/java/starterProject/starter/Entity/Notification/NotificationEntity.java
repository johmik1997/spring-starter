package starterProject.starter.Entity.Notification;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationEntity {

    @Id
    @GeneratedValue
    private  long id;

    private String userUuid; // Changed from userId

    private String message;

    private boolean isRead = false;

    private LocalDateTime createdAt = LocalDateTime.now();
    private String questionUuid;
}
