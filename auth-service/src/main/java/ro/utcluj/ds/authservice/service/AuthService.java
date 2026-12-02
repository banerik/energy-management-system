package ro.utcluj.ds.authservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import ro.utcluj.ds.authservice.dto.*;
import ro.utcluj.ds.authservice.entity.Credential;
import ro.utcluj.ds.authservice.entity.UserRole;
import ro.utcluj.ds.authservice.repository.CredentialRepository;
import ro.utcluj.ds.authservice.util.JwtUtil;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final CredentialRepository credentialRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${user.service.url:http://user-service:8080/users}")
    private String userServiceUrl;

    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO dto) {
        Credential cred = credentialRepository.findByUsernameIgnoreCaseCustom(dto.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password."));

        boolean matches = passwordEncoder.matches(dto.getPassword(), cred.getPassword())
                || dto.getPassword().equals(cred.getPassword());

        if (!matches) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        String token = jwtUtil.generateToken(cred.getId(), cred.getUsername(), cred.getRole().name());

        String name = cred.getUsername();
        try {
            RestClient restClient = RestClient.create();
            Map<?, ?> userProfile = restClient.get()
                    .uri(userServiceUrl + "/" + cred.getId())
                    .retrieve()
                    .body(Map.class);
            if (userProfile != null && userProfile.containsKey("name")) {
                name = (String) userProfile.get("name");
            }
        } catch (Exception e) {
            log.warn("Could not retrieve user profile from user-service for {}: {}", cred.getUsername(), e.getMessage());
        }

        return AuthResponseDTO.builder()
                .token(token)
                .id(cred.getId())
                .username(cred.getUsername())
                .name(name)
                .role(cred.getRole())
                .build();
    }

    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO dto) {
        if (credentialRepository.existsByUsernameIgnoreCaseCustom(dto.getUsername())) {
            throw new IllegalArgumentException("Username is already taken.");
        }

        UUID userId = UUID.randomUUID();
        String hashedPassword = passwordEncoder.encode(dto.getPassword());
        UserRole assignedRole = UserRole.CLIENT; // Hardcoded to CLIENT for public registration

        Credential cred = Credential.builder()
                .id(userId)
                .username(dto.getUsername())
                .password(hashedPassword)
                .role(assignedRole)
                .build();
        credentialRepository.save(cred);

        // Call user-service to persist the profile in user_db
        try {
            RestClient restClient = RestClient.create();
            Map<String, Object> userPayload = Map.of(
                    "id", userId.toString(),
                    "username", dto.getUsername(),
                    "password", hashedPassword,
                    "name", dto.getName(),
                    "address", dto.getAddress() != null ? dto.getAddress() : "",
                    "role", assignedRole.name()
            );

            restClient.post()
                    .uri(userServiceUrl + "/internal/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(userPayload)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.error("Failed to propagate registered user to user-service: {}", e.getMessage());
        }

        String token = jwtUtil.generateToken(userId, dto.getUsername(), assignedRole.name());

        return AuthResponseDTO.builder()
                .token(token)
                .id(userId)
                .username(dto.getUsername())
                .name(dto.getName())
                .role(assignedRole)
                .build();
    }

    @Transactional
    public void saveInternalCredential(InternalCredentialDTO dto) {
        String pass = dto.getPassword();
        if (pass != null && !pass.startsWith("$2a$") && !pass.startsWith("$2b$")) {
            pass = passwordEncoder.encode(pass);
        }

        Credential cred = Credential.builder()
                .id(dto.getId())
                .username(dto.getUsername())
                .password(pass)
                .role(dto.getRole())
                .build();
        credentialRepository.save(cred);
    }

    @Transactional
    public void deleteInternalCredential(UUID id) {
        credentialRepository.deleteById(id);
    }

    public TokenValidationDTO validateToken(String token) {
        boolean valid = jwtUtil.validateToken(token);
        if (!valid) {
            return TokenValidationDTO.builder().valid(false).build();
        }

        return TokenValidationDTO.builder()
                .valid(true)
                .userId(jwtUtil.extractUserId(token))
                .username(jwtUtil.extractUsername(token))
                .role(UserRole.valueOf(jwtUtil.extractRole(token)))
                .build();
    }
}

