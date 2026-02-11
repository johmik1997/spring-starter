package starterProject.starter.Dto.Response.Provider;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
@Data
public class ProviderResponse {


        private Long id;

        private String name;

        private String email;

        private String phoneNumber;

        private String region;

        private String city;

        private String subCity;

        private String woreda;

        private String kebele;

        private String profilePicture;

        private String providerUuid;

        private Boolean isActive;

        private LocalDateTime createdAt;

        private LocalDateTime updatedAt;
    }


