package uz.company.hrms.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import uz.company.hrms.entity.Department;
import uz.company.hrms.entity.User;
import uz.company.hrms.enums.Role;
import uz.company.hrms.repository.DepartmentRepository;
import uz.company.hrms.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Seeds demo accounts and sample departments so the API can be tried right away.
 * Enabled with {@code app.demo.enabled=true} (env {@code APP_DEMO_ENABLED=true}).
 */
@Component
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {

    public static final String DEMO_ADMIN_EMAIL = "admin@demo.com";
    public static final String DEMO_USER_EMAIL = "user@demo.com";
    public static final Set<String> DEMO_EMAILS = Set.of(DEMO_ADMIN_EMAIL, DEMO_USER_EMAIL);

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UserRepository userRepository,
                          DepartmentRepository departmentRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        createUser(DEMO_ADMIN_EMAIL, "Demo Admin", "Admin123!", Role.ADMIN);
        createUser(DEMO_USER_EMAIL, "Demo User", "User123!", Role.USER);

        if (departmentRepository.count() == 0) {
            for (String name : List.of("Human Resources", "Finance", "IT Department", "Security")) {
                departmentRepository.save(new Department(null, name, new ArrayList<>(), new ArrayList<>()));
            }
            log.info("Demo departments created");
        }
    }

    private void createUser(String email, String fullName, String password, Role role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        userRepository.save(new User(null, email, fullName, passwordEncoder.encode(password), role));
        log.info("Demo account created: {} ({})", email, role);
    }
}
