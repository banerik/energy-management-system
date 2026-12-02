package ro.utcluj.ds.monitoringservice.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HourlyConsumptionDTO {

    private Integer hour; // 0 to 23
    private Double consumption; // Energy in kWh for this hour
    private Boolean exceeded; // True if consumption > device maxHourlyConsumption
}
