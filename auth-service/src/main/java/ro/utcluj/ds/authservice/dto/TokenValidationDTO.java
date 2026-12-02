package ro.utcluj.ds.authservice.dto;

import lombok.*;
import ro.utcluj.ds.authservice.entity.UserRole;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenValidationDTO {
    private boolean valid;
    private UUID userId;
    private String username;
    private UserRole role;
}

