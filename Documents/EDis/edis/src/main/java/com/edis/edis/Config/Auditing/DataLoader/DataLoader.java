package com.edis.edis.Config.Auditing.DataLoader;


import com.edis.edis.Entity.User.UserEntity;
import com.edis.edis.Entity.UserRole.Privilege;
import com.edis.edis.Entity.UserRole.Role;
import com.edis.edis.Entity.provider.ProviderEntity;
import com.edis.edis.Enums.User.Gender;
import com.edis.edis.Enums.User.Status;
import com.edis.edis.Enums.User.UserType;
import com.edis.edis.Repository.ProviderRepository;
import com.edis.edis.Repository.Role.PrivilegeRepository;
import com.edis.edis.Repository.Role.RoleRepository;
import com.edis.edis.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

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

            System.out.println("✅ Default Super Admin seeded");
        } else {
            System.out.println("⚡ Users already exist, skipping seeding");
        }
    }

}