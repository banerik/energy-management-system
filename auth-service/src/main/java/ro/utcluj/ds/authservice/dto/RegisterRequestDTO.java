package ro.utcluj.ds.authservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import ro.utcluj.ds.authservice.entity.UserRole;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequestDTO {

    @NotBlank(message = "Username cannot be empty.")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters.")
    private String username;

    @NotBlank(message = "Password cannot be empty.")
    @Size(min = 4, max = 10, message = "Password must be between 4 and 10 characters.")
    private String password;

    @NotBlank(message = "Full name cannot be empty.")
    private String name;

    @NotBlank(message = "Address cannot be empty.")
    @Size(min = 4, message = "Address must be at least 4 characters.")
    private String address;

    private UserRole role;
}
