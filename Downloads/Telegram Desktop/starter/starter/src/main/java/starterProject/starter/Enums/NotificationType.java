package starterProject.starter.Enums;

public enum NotificationType {
    QUESTION_CREATED("question_created"),
    QUESTION_ANSWERED("question_answered"),
    NEW_MESSAGE("new_message"),
    SYSTEM("system");

    private final String value;

    NotificationType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}