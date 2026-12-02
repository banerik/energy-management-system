package ro.utcluj.ds.deviceservice.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceResponseDTO {
    private UUID id;
    private String description;
    private String address;
    private Double maxHourlyConsumption;
    private UUID userId;
}
