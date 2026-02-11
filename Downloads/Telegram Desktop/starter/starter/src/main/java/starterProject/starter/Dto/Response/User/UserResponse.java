package starterProject.starter.Dto.Response.User;

import lombok.Getter;
import lombok.Setter;
import starterProject.starter.Enums.User.Gender;
import starterProject.starter.Enums.User.Status;
import starterProject.starter.Enums.User.UserType;

import java.time.Instant;

@Getter
@Setter
public class UserResponse{

    private String userUuid;
    private String email;
    private String title;
    private String firstName;
    private String fatherName;
    //    private String grandFatherName;
    private Gender Gender;
    private Instant createdAt;
    private String username;

    private String mobilePhone;
    private Status userStatus;
    private UserType userType;
    //    private String providerUuid;
    private String profilePicture;

    //    private boolean emailVerificationStatus;
//    private boolean phoneVerificationStatus;
    private boolean isDeleted;
    private String roleUuid;
    private String roleName;
    private String providerName;
    private long totalPages;
//    private String PharmacyUuid;
//    private String stockLocationName;

    long totalElements;
    int pageNumber;
}

