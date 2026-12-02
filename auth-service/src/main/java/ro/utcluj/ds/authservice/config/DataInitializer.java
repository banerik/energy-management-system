package ro.utcluj.ds.authservice.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import ro.utcluj.ds.authservice.entity.Credential;
import ro.utcluj.ds.authservice.entity.UserRole;
import ro.utcluj.ds.authservice.repository.CredentialRepository;

import java.util.UUID;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CredentialRepository credentialRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${seed.admin.username:}")
    private String adminUsername;

    @Value("${seed.admin.password:}")
    private String adminPassword;

    @Value("${seed.client.username:}")
    private String clientUsername;

    @Value("${seed.client.password:}")
    private String clientPassword;

    @Override
    public void run(String... args) {
        if (isConfigured(adminUsername, adminPassword)) {
            seedIfMissing(adminUsername, adminPassword, UUID.randomUUID(), UserRole.ADMIN);
        }
        if (isConfigured(clientUsername, clientPassword)) {
            seedIfMissing(clientUsername, clientPassword, UUID.randomUUID(), UserRole.CLIENT);
        }
    }

    private boolean isConfigured(String username, String password) {
        return username != null && !username.isBlank() && password != null && !password.isBlank();
    }

    private void seedIfMissing(String username, String plainPassword, UUID id, UserRole role) {
        if (!credentialRepository.existsByUsername(username)) {
            Credential cred = Credential.builder()
                    .id(id)
                    .username(username)
                    .password(passwordEncoder.encode(plainPassword))
                    .role(role)
                    .build();
            credentialRepository.save(cred);
            log.info("Initialized seeded credential for: {} [{}]", username, role);
        }
    }
}
