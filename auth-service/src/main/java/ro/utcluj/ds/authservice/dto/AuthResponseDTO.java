package ro.utcluj.ds.authservice.dto;

import lombok.*;
import ro.utcluj.ds.authservice.entity.UserRole;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDTO {
    private String token;
    private UUID id;
    private String username;
    private String name;
    private UserRole role;
}

