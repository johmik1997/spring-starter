package starterProject.starter.Dto;

import java.util.Map;

// NotificationDto.java
public class NotificationDto {
    private Long id;
    private String userUuid;
    private String questionUuid;  // Optional - for question-related notifications
    private String title;
    private String message;
    private String type;  // 'question_created', 'question_answered', 'system', etc.
    private Boolean isRead;
    private String createdAt;  // ISO 8601 format
    private Map<String, Object> metadata;  // Additional data

    // Constructors
    public NotificationDto() {}

    public NotificationDto(Long id, String userUuid, String title, String message,
                           String type, Boolean isRead, String createdAt) {
        this.id = id;
        this.userUuid = userUuid;
        this.title = title;
        this.message = message;
        this.type = type;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUserUuid() { return userUuid; }
    public void setUserUuid(String userUuid) { this.userUuid = userUuid; }

    public String getQuestionUuid() { return questionUuid; }
    public void setQuestionUuid(String questionUuid) { this.questionUuid = questionUuid; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }

    public static class MessageResponse {
        private String message;

        public MessageResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

    }
}
