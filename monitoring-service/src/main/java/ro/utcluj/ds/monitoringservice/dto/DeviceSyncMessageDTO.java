package ro.utcluj.ds.monitoringservice.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class DeviceSyncMessageDTO {

    private String action; // CREATE, UPDATE, DELETE, ASSIGN
    private UUID deviceId;
    private UUID userId;
    private String description;
    private Double maxHourlyConsumption;
}
