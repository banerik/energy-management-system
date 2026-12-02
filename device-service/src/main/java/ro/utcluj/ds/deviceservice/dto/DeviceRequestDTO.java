package ro.utcluj.ds.deviceservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceRequestDTO {

    @NotBlank(message = "Description cannot be blank")
    private String description;

    @NotBlank(message = "Address cannot be blank")
    private String address;

    @NotNull(message = "Maximum hourly consumption is required")
    @Positive(message = "Maximum hourly consumption must be positive")
    private Double maxHourlyConsumption;

    private UUID userId;
}
