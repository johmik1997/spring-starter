package starterProject.starter.Entity.provider;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import starterProject.starter.Config.Auditing.Audits.DateAudit;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "provider")
@AllArgsConstructor
@NoArgsConstructor
public class ProviderEntity extends DateAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Generated UUID for provider identity
    @Column(nullable = false, unique = true, length = 40)
    private String providerUuid = UUID.randomUUID().toString();

    @Size(min = 5, max = 50)
    @Email
    @Column(nullable = false, unique = true)
    private String email;

    @Size(min = 5, max = 30)
    @Column(nullable = false)
    private String name;

    @Size(min = 4, max = 14)
    private String phoneNumber;

    private String region;
    private String city;
    private String subCity;
    private String woreda;
    private String kebele;

    private String profilePicture;

    @Column(nullable = false)
    private Boolean isActive = true;
}
