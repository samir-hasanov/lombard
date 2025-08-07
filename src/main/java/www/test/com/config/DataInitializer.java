package www.test.com.config;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import www.test.com.entity.Permission;
import www.test.com.entity.Role;
import www.test.com.entity.User;
import www.test.com.repository.PermissionRepository;
import www.test.com.repository.RoleRepository;
import www.test.com.repository.UserRepository;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    @Autowired
    @Qualifier("customPasswordEncoderForDefaultAdminUser")
    private PasswordEncoder passwordEncoder;

    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        try {
            log.info("Starting database initialization...");
            createDefaultPermissions();
            createDefaultRoles();
            createDefaultAdminUser();
            log.info("Database initialization completed successfully");
        } catch (Exception e) {
            log.error("Database initialization failed: {}", e.getMessage(), e);
            // Exception tuluyaq "mence duzdu"
        }
    }

    private void createDefaultPermissions() {
        try {
            log.info("Creating default permissions...");
            String[] permissions = {
                    "USER_READ", "USER_WRITE", "USER_DELETE",
                    "PLEDGE_READ", "PLEDGE_WRITE", "PLEDGE_DELETE",
                    "CUSTOMER_READ", "CUSTOMER_WRITE", "CUSTOMER_DELETE",
                    "CREDIT_READ", "CREDIT_WRITE", "CREDIT_DELETE"
            };

            for (String permissionName : permissions) {
                if (!permissionRepository.findByName(permissionName).isPresent()) {
                    Permission permission = new Permission();
                    permission.setName(permissionName);
                    permissionRepository.save(permission);
                    log.debug("Created permission: {}", permissionName);
                }
            }
            log.info("Default permissions created successfully");
        } catch (Exception e) {
            log.error("Error creating default permissions: {}", e.getMessage(), e);
            throw e;
        }
    }

    private void createDefaultRoles() {
        try {
            log.info("Creating default roles...");

            // USER role
            Role userRole = roleRepository.findByName("USER")
                    .orElseGet(() -> {
                        Role role = new Role();
                        role.setName("USER");
                        return roleRepository.save(role);
                    });

            // Add basic permissions to USER role
            Set<Permission> userPermissions = new HashSet<>();
            userPermissions.add(permissionRepository.findByName("USER_READ").orElseThrow());
            userPermissions.add(permissionRepository.findByName("PLEDGE_READ").orElseThrow());
            userPermissions.add(permissionRepository.findByName("CUSTOMER_READ").orElseThrow());
            userPermissions.add(permissionRepository.findByName("CREDIT_READ").orElseThrow());
            userRole.setPermissions(userPermissions);
            roleRepository.save(userRole);
            log.info("USER role created with {} permissions", userRole.getPermissions().size());

            // ADMIN role
            Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseGet(() -> {
                        Role role = new Role();
                        role.setName("ADMIN");
                        return roleRepository.save(role);
                    });

            // Add all permissions to ADMIN role
            Set<Permission> allPermissions = new HashSet<>(
                    permissionRepository.findAll()
            );
            adminRole.setPermissions(allPermissions);
            roleRepository.save(adminRole);
            log.info("ADMIN role created with {} permissions", adminRole.getPermissions().size());

        } catch (Exception e) {
            log.error("Error creating default roles: {}", e.getMessage(), e);
            throw e;
        }
    }


    private void createDefaultAdminUser() {
        try {
            log.info("Checking for default admin user...");

            String defaultAdminUsername = "s.hasanov";
            String defaultAdminEmail = "samirhasanov18@gmail.com";

            // Əgər admin istifadəçi varsa, heç nə etmirik
            if (userRepository.findByUsername(defaultAdminUsername).isPresent()) {
                log.info("Default admin user already exists.");
                return;
            }

            // ADMIN rolu varsa götürürük, yoxdursa Exception tuluyaq
            Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseThrow(() -> new RuntimeException("ADMIN role not found"));

            // Default Admini yaradaq!
            User adminUser = User.builder()
                    .username(defaultAdminUsername)
                    .email(defaultAdminEmail)
                    .password(passwordEncoder.encode("Samir1992@"))// şifrəni encode edim yoxluyaq gorek encoder ucun bean yaratmisig
                    .active(true)
                    .createdAt(Instant.now())
                    .build();

            adminUser.addRole(adminRole);
            userRepository.save(adminUser);

            log.info("Default admin user created successfully.");
        } catch (Exception e) {
            log.error("Error creating default admin user: {}", e.getMessage(), e);
            throw e;
        }
    }
}