package starterProject.starter.Controller.ImageUpload;
import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import starterProject.starter.Dto.Request.User.EditProfileRequest;

import starterProject.starter.Service.User.UpdateProfileService;


import java.io.File;
import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/user")
@AllArgsConstructor
public class ImageUploadController {
private final UpdateProfileService updateProfileService;
    @PostMapping(path = "/uploads",consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})

    public ResponseEntity<?> handleFileUpload(@RequestParam("file") MultipartFile file){
        String fileName=file.getOriginalFilename();

        try {
            file.transferTo(new File("c:\\uploads\\" + fileName));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
return ResponseEntity.ok("file uploaded successfully");
    }




    @PutMapping(value = "/update/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('ROLE_edit_profile')")
    public ResponseEntity<?> createAnswer(
            @RequestPart("email") String email,
            @RequestPart(value = "profilePicture", required = false) MultipartFile profilePicture,
            @RequestPart("firstName") String firstName,
            @RequestPart("lastName") String lastName,
            @RequestPart("phoneNumber") String phoneNumber,
            @RequestPart("title") String title,
            @RequestParam ("userUuid") String userUuid) {

        EditProfileRequest userRequest = new EditProfileRequest();
        userRequest.setEmail(email);
        userRequest.setFirstName(firstName);
        userRequest.setFatherName(lastName);
        userRequest.setProfilePicture(profilePicture);
        userRequest.setMobilePhone(phoneNumber);
        userRequest.setTitle(title);
        return updateProfileService.updateProfile(userRequest,userUuid);
    }

}