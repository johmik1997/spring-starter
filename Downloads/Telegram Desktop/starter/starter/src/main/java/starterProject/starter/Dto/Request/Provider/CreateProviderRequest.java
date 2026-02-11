package starterProject.starter.Dto.Request.Provider;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateProviderRequest {

    @NotBlank
    @Size(min = 5, max = 50)
    @Email
    private String email;

    @NotBlank
    @Size(min = 4, max = 14)
    private String phoneNumber;
    @NotBlank                   
    @Size(min = 5, max=30)
    private String name;
    @NotBlank
    private String region;

    @NotBlank
    private String city;

    @NotBlank
    private String subCity;

    @NotBlank
    private String woreda;

    private String kebele;

    private String profilePicture;  // optional (can be null or a base64 URL)

}
