package ro.utcluj.ds.authservice.dto;

import lombok.*;
import ro.utcluj.ds.authservice.entity.UserRole;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternalCredentialDTO {
    private UUID id;
    private String username;
    private String password;
    private UserRole role;
}

