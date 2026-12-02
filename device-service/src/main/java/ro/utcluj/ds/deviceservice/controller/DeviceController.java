package ro.utcluj.ds.deviceservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.utcluj.ds.deviceservice.dto.DeviceRequestDTO;
import ro.utcluj.ds.deviceservice.dto.DeviceResponseDTO;
import ro.utcluj.ds.deviceservice.service.DeviceService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/devices")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Device Management", description = "Endpoints for managing smart energy metering devices and user associations")
public class DeviceController {

    private final DeviceService deviceService;

    @Operation(summary = "Get all devices", description = "Retrieves a list of all devices in the system")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of devices")
    @GetMapping
    public ResponseEntity<List<DeviceResponseDTO>> getAllDevices() {
        return ResponseEntity.ok(deviceService.findAll());
    }

    @Operation(summary = "Get device by ID", description = "Retrieves details of a specific device by its UUID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device found"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DeviceResponseDTO> getDeviceById(@PathVariable UUID id) {
        return ResponseEntity.ok(deviceService.findById(id));
    }

    @Operation(summary = "Get devices by User ID", description = "Retrieves all devices assigned to a specific user (Client view)")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved user's devices")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DeviceResponseDTO>> getDevicesByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(deviceService.findByUserId(userId));
    }

    @Operation(summary = "Create device", description = "Creates a new smart metering device")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Device created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error")
    })
    @PostMapping
    public ResponseEntity<DeviceResponseDTO> createDevice(@Valid @RequestBody DeviceRequestDTO dto) {
        DeviceResponseDTO created = deviceService.create(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @Operation(summary = "Update device", description = "Updates details of an existing device")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<DeviceResponseDTO> updateDevice(@PathVariable UUID id, @Valid @RequestBody DeviceRequestDTO dto) {
        return ResponseEntity.ok(deviceService.update(id, dto));
    }

    @Operation(summary = "Assign device to user", description = "Assigns or reassigns a device to a user ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device successfully assigned to user"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @PutMapping("/{id}/assign/{userId}")
    public ResponseEntity<DeviceResponseDTO> assignDeviceToUser(@PathVariable UUID id, @PathVariable UUID userId) {
        return ResponseEntity.ok(deviceService.assignToUser(id, userId));
    }

    @Operation(summary = "Delete device", description = "Deletes a device from the system")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Device deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable UUID id) {
        deviceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
