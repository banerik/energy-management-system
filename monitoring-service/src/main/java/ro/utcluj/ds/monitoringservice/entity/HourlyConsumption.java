package ro.utcluj.ds.monitoringservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "hourly_consumptions",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_device_date_hour", columnNames = {"device_id", "date", "hour"})
        },
        indexes = {
                @Index(name = "idx_device_date", columnList = "device_id, date")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HourlyConsumption {

    @Id
    private UUID id;

    @Column(name = "device_id", nullable = false)
    private UUID deviceId;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "hour", nullable = false)
    private Integer hour; // 0 to 23

    @Column(name = "total_consumption", nullable = false)
    private Double totalConsumption;
}
