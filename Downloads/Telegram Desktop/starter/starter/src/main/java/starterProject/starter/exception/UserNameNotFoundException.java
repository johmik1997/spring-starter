package starterProject.starter.exception;

public class UserNameNotFoundException extends RuntimeException{
    public UserNameNotFoundException(String msg) {
        super(msg);
    }
}
