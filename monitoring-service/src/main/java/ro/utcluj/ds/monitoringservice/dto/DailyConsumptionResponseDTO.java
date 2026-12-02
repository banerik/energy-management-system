package ro.utcluj.ds.monitoringservice.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyConsumptionResponseDTO {

    private UUID deviceId;
    private LocalDate date;
    private Double maxHourlyConsumption;
    private Double totalDailyConsumption;
    private List<HourlyConsumptionDTO> hourlyData;
}
