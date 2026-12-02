package ro.utcluj.ds.userservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import ro.utcluj.ds.userservice.dto.UserRequestDTO;
import ro.utcluj.ds.userservice.dto.UserResponseDTO;
import ro.utcluj.ds.userservice.entity.User;
import ro.utcluj.ds.userservice.entity.UserRole;
import ro.utcluj.ds.userservice.exception.ResourceNotFoundException;
import ro.utcluj.ds.userservice.publisher.UserSyncPublisher;
import ro.utcluj.ds.userservice.repository.UserRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserSyncPublisher userSyncPublisher;

    @Value("${auth.service.url:http://auth-service:8082/auth}")
    private String authServiceUrl;

    @Transactional(readOnly = true)
    public List<UserResponseDTO> findAll() {
        return userRepository.findAllOrderByNameAsc().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponseDTO findById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapToResponse(user);
    }

    @Transactional
    public UserResponseDTO create(UserRequestDTO dto) {
        if (userRepository.existsByUsernameIgnoreCaseCustom(dto.getUsername())) {
            throw new IllegalArgumentException("Username already in use: " + dto.getUsername());
        }

        User user = User.builder()
                .username(dto.getUsername())
                .password(dto.getPassword())
                .name(dto.getName())
                .address(dto.getAddress())
                .role(dto.getRole())
                .build();

        User saved = userRepository.save(user);

        // Publish sync event to RabbitMQ
        userSyncPublisher.publishUserCreated(saved.getId(), saved.getUsername());

        // Sync credentials to auth-service
        try {
            RestClient restClient = RestClient.create();
            restClient.post()
                    .uri(authServiceUrl + "/internal/credentials")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "id", saved.getId().toString(),
                            "username", saved.getUsername(),
                            "password", saved.getPassword(),
                            "role", saved.getRole().name()
                    ))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.warn("Could not sync credential to auth-service: {}", e.getMessage());
        }

        return mapToResponse(saved);
    }

    @Transactional
    public void registerInternal(UUID id, String username, String password, String name, String address, UserRole role) {
        if (!userRepository.existsById(id)) {
            userRepository.insertUserWithId(id, username, password, name, address, role.name());
            userSyncPublisher.publishUserCreated(id, username);
        }
    }

    @Transactional
    public UserResponseDTO update(UUID id, UserRequestDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!user.getUsername().equalsIgnoreCase(dto.getUsername())
                && userRepository.existsByUsernameIgnoreCaseCustom(dto.getUsername())) {
            throw new IllegalArgumentException("Username already in use: " + dto.getUsername());
        }

        user.setUsername(dto.getUsername());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()
                && !dto.getPassword().equalsIgnoreCase("kept123")
                && !dto.getPassword().equalsIgnoreCase("unchanged")) {
            user.setPassword(dto.getPassword());
        }
        user.setName(dto.getName());
        user.setAddress(dto.getAddress());
        user.setRole(dto.getRole());

        User updated = userRepository.save(user);

        // Publish sync event to RabbitMQ
        userSyncPublisher.publishUserUpdated(updated.getId(), updated.getUsername());

        // Sync updated credentials to auth-service
        try {
            RestClient restClient = RestClient.create();
            restClient.post()
                    .uri(authServiceUrl + "/internal/credentials")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "id", updated.getId().toString(),
                            "username", updated.getUsername(),
                            "password", updated.getPassword(),
                            "role", updated.getRole().name()
                    ))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.warn("Could not sync updated credential to auth-service: {}", e.getMessage());
        }

        return mapToResponse(updated);
    }

    @Transactional
    public void delete(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);

        // Publish sync event to RabbitMQ
        userSyncPublisher.publishUserDeleted(id);

        try {
            RestClient restClient = RestClient.create();
            restClient.delete()
                    .uri(authServiceUrl + "/internal/credentials/" + id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.warn("Could not delete credential in auth-service: {}", e.getMessage());
        }
    }

    private UserResponseDTO mapToResponse(User user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .address(user.getAddress())
                .role(user.getRole())
                .build();
    }
}
