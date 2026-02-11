package starterProject.starter.Service.User;

import org.springframework.http.ResponseEntity;
import starterProject.starter.Dto.Request.User.EditProfileRequest;
 import java.lang.String;

public interface UpdateProfileService {
    ResponseEntity<?> updateProfile(EditProfileRequest editProfileRequest, String userUuid);
}
