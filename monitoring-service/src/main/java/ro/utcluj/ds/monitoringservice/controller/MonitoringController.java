package ro.utcluj.ds.monitoringservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.utcluj.ds.monitoringservice.dto.DailyConsumptionResponseDTO;
import ro.utcluj.ds.monitoringservice.dto.SensorMeasurementDTO;
import ro.utcluj.ds.monitoringservice.service.MonitoringService;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/monitoring")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Monitoring & Data Collection", description = "Endpoints for energy consumption aggregation, historical data, and sensor readings")
public class MonitoringController {

    private final MonitoringService monitoringService;

    @Operation(summary = "Get daily hourly consumption", description = "Returns hourly aggregated energy values (0..23) for a specific device and calendar date")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Daily consumption retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid device ID or date format")
    })
    @GetMapping("/devices/{deviceId}")
    public ResponseEntity<DailyConsumptionResponseDTO> getDailyConsumption(
            @PathVariable UUID deviceId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        LocalDate targetDate = date != null ? date : LocalDate.now();
        DailyConsumptionResponseDTO response = monitoringService.getDailyConsumption(deviceId, targetDate);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Manually submit sensor reading", description = "Allows submitting a sensor reading directly (useful for testing and Swagger)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reading accepted and processed")
    })
    @PostMapping("/measurements")
    public ResponseEntity<String> submitMeasurement(@RequestBody SensorMeasurementDTO measurement) {
        monitoringService.recordMeasurement(measurement);
        return ResponseEntity.ok("Measurement recorded successfully.");
    }
}
