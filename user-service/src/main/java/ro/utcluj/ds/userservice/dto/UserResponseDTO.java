package ro.utcluj.ds.userservice.dto;

import lombok.*;
import ro.utcluj.ds.userservice.entity.UserRole;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {
    private UUID id;
    private String username;
    private String name;
    private String address;
    private UserRole role;
}
