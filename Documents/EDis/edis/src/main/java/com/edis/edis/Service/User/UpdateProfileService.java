package com.edis.edis.Service.User;

import com.edis.edis.Dto.Request.User.EditProfileRequest;
import org.springframework.http.ResponseEntity;

public interface UpdateProfileService {
    ResponseEntity<?> updateProfile(EditProfileRequest editProfileRequest, String userUuid);
}
