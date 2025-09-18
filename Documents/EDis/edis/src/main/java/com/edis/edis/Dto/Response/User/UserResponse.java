package com.edis.edis.Dto.Response.User;

import com.edis.edis.Enums.User.Gender;
import com.edis.edis.Enums.User.Status;
import com.edis.edis.Enums.User.UserType;
import lombok.Getter;
import lombok.Setter;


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

