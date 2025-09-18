package com.edis.edis.Service.User;

import com.edis.edis.Dto.Request.Password.ChangePasswordRequest;
import com.edis.edis.Dto.Request.Password.ForgotPassword;
import com.edis.edis.Dto.Request.Password.ResetPasswordRequest;
import com.edis.edis.Dto.Request.User.AuthRequest;
import com.edis.edis.Dto.Request.User.CreateUserRequest;
import com.edis.edis.Dto.Request.User.SignUpRequest;
import com.edis.edis.Dto.Request.User.UserRequest;
import com.edis.edis.Dto.Response.MessageResponse;
import com.edis.edis.Dto.Response.PaginatedResponse.PaginatedResponse;
import com.edis.edis.Dto.Response.User.UserResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.util.List;

public interface UserService {
    ResponseEntity<?> AuthenticateUser(AuthRequest authRequest);

    ResponseEntity<?> Save(SignUpRequest signUpRequest);
    ResponseEntity<?> createUser(CreateUserRequest createUserRequest);
    ResponseEntity<MessageResponse> updateUser(String userUuid, UserRequest userRequest);
    ResponseEntity<?>forgotPassword(ForgotPassword forgotPassword);
    ResponseEntity<?> updateUserStatus(String userUuid);
    ResponseEntity<?> deleteUser(String userUuid);

    UserResponse getUser(String userUuid);

    ResponseEntity<?> sendPasswordResetCode(String email);

    PaginatedResponse<UserResponse> getUsers(String search, Pageable pageable);

    List<UserResponse> getPayerUsers(int page, int limit);

    ResponseEntity<?> resetPassword(ResetPasswordRequest resetPasswordDetail);

    ResponseEntity<?> changePassword(ChangePasswordRequest resetPasswordDetail, String userUuid);

    ResponseEntity<?> verifyAccount(String emailVerificationToken);

    ResponseEntity<?> checkResetCode(String verificationCode,String email);

    List<UserResponse> searchUsers(String searchKey, int page, int limit);

    ResponseEntity<?> editProfile(String userUuid, MultipartFile profilePicture) throws IOException;

    UserResponse getProfile(String userUuid);

    ResponseEntity<?> getPatients(Pageable pageable);
    ResponseEntity<?> getUserStatus(String userUuid);
    PaginatedResponse<UserResponse> getInactiveUsers(String search, Pageable pageable);
}
