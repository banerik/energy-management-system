package ro.utcluj.ds.monitoringservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(
        name = "device_references",
        indexes = {
                @Index(name = "idx_device_ref_user", columnList = "user_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceReference {

    @Id
    @Column(name = "device_id", nullable = false)
    private UUID deviceId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "description")
    private String description;

    @Column(name = "max_hourly_consumption")
    private Double maxHourlyConsumption;
}
