package starterProject.starter.Config.Auditing.DataLoader;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import starterProject.starter.Entity.User.UserEntity;
import starterProject.starter.Entity.UserRole.Privilege;
import starterProject.starter.Entity.UserRole.Role;
import starterProject.starter.Entity.provider.ProviderEntity;
import starterProject.starter.Enums.User.Gender;
import starterProject.starter.Enums.User.Status;
import starterProject.starter.Enums.User.UserType;
import starterProject.starter.Repository.ProviderRepository;
import starterProject.starter.Repository.Role.PrivilegeRepository;
import starterProject.starter.Repository.Role.RoleRepository;
import starterProject.starter.Repository.UserRepository;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final PrivilegeRepository privilegeRepo;
    private final RoleRepository roleRepo;
    private final ProviderRepository providerRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    @Override
    public void run(String... args) {
        if (userRepo.count() == 0) {
            // === Privileges ===
            Privilege createUser = privilegeRepo.findByPrivilegeName("CREATE_USER")
                    .orElseGet(() -> {
                        Privilege p = new Privilege();
                        p.setPrivilegeName("CREATE_USER");
                        p.setPrivilegeDescription("Can create users");
                        p.setPrivilegeCategory("USER_MANAGEMENT");
                        return privilegeRepo.save(p);
                    });

            Privilege manageRoles = privilegeRepo.findByPrivilegeName("MANAGE_ROLE")
                    .orElseGet(() -> {
                        Privilege p = new Privilege();
                        p.setPrivilegeName("MANAGE_ROLE");
                        p.setPrivilegeDescription("Can manage roles and privileges");
                        p.setPrivilegeCategory("ROLE_MANAGEMENT");
                        return privilegeRepo.save(p);
                    });

// build the set outside
            Set<Privilege> superAdminPrivileges = Set.of(createUser, manageRoles);

            Role superAdmin = roleRepo.findByRoleName("SUPER_ADMIN")
                    .orElseGet(() -> {
                        Role r = new Role();
                        r.setRoleName("SUPER_ADMIN");
                        r.setRoleDescription("Super administrator with full access");
                        r.setPrivileges(superAdminPrivileges);
                        return roleRepo.save(r);
                    });


            // === Provider ===
            ProviderEntity provider = providerRepo.findByEmail("admin@edis.com")
                    .orElseGet(() -> {
                        ProviderEntity p = new ProviderEntity();
                        p.setEmail("admin@edis.com");
                        p.setPhoneNumber("0912345678");
                        p.setName("EDIS HQ");
                        p.setRegion("Addis Ababa");
                        p.setCity("Addis Ababa");
                        p.setSubCity("Bole");
                        p.setWoreda("01");
                        return providerRepo.save(p);
                    });


            // === Super Admin User ===
            UserEntity u = new UserEntity();
            u.setEmail("superadmin@edis.com");
            u.setPassword(passwordEncoder.encode("admin@123"));
            u.setTitle("Mr");
            u.setFirstName("Super");
            u.setFatherName("Admin");
            u.setGrandFatherName("System");
            u.setMobilePhone("0912345678");
            u.setGender(Gender.Male);
            u.setUserStatus(Status.ACTIVE);
            u.setUserType(UserType.SuperAdmin);
            u.setProvider(provider);
            u.setRole(superAdmin);
            userRepo.save(u);
        }}}