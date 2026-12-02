package ro.utcluj.ds.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import ro.utcluj.ds.userservice.entity.UserRole;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequestDTO {

    @NotBlank(message = "Username cannot be blank.")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters.")
    private String username;

    @NotBlank(message = "Password cannot be blank.")
    @Size(min = 4, max = 10, message = "Password must be between 4 and 10 characters.")
    private String password;

    @NotBlank(message = "Name cannot be blank.")
    private String name;

    @NotBlank(message = "Address cannot be blank.")
    @Size(min = 4, message = "Address must be at least 4 characters.")
    private String address;

    @NotNull(message = "Role must be specified (ADMIN or CLIENT).")
    private UserRole role;
}
