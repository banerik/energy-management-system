package ro.utcluj.ds.deviceservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utcluj.ds.deviceservice.dto.DeviceRequestDTO;
import ro.utcluj.ds.deviceservice.dto.DeviceResponseDTO;
import ro.utcluj.ds.deviceservice.entity.Device;
import ro.utcluj.ds.deviceservice.exception.ResourceNotFoundException;
import ro.utcluj.ds.deviceservice.publisher.DeviceSyncPublisher;
import ro.utcluj.ds.deviceservice.repository.DeviceRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceSyncPublisher deviceSyncPublisher;

    @Transactional(readOnly = true)
    public List<DeviceResponseDTO> findAll() {
        return deviceRepository.findAllOrderedCustom().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DeviceResponseDTO findById(UUID id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with id: " + id));
        return mapToResponse(device);
    }

    @Transactional(readOnly = true)
    public List<DeviceResponseDTO> findByUserId(UUID userId) {
        return deviceRepository.findByUserIdCustom(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public DeviceResponseDTO create(DeviceRequestDTO dto) {
        Device device = Device.builder()
                .description(dto.getDescription())
                .address(dto.getAddress())
                .maxHourlyConsumption(dto.getMaxHourlyConsumption())
                .userId(dto.getUserId())
                .build();

        Device saved = deviceRepository.save(device);
        deviceSyncPublisher.publishDeviceCreated(saved);
        return mapToResponse(saved);
    }

    @Transactional
    public DeviceResponseDTO update(UUID id, DeviceRequestDTO dto) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with id: " + id));

        device.setDescription(dto.getDescription());
        device.setAddress(dto.getAddress());
        device.setMaxHourlyConsumption(dto.getMaxHourlyConsumption());
        device.setUserId(dto.getUserId());

        Device updated = deviceRepository.save(device);
        deviceSyncPublisher.publishDeviceUpdated(updated);
        return mapToResponse(updated);
    }

    @Transactional
    public DeviceResponseDTO assignToUser(UUID deviceId, UUID userId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with id: " + deviceId));

        device.setUserId(userId);
        Device updated = deviceRepository.save(device);
        deviceSyncPublisher.publishDeviceAssigned(updated);
        return mapToResponse(updated);
    }

    @Transactional
    public void delete(UUID id) {
        if (!deviceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Device not found with id: " + id);
        }
        deviceRepository.deleteById(id);
        deviceSyncPublisher.publishDeviceDeleted(id);
    }

    private DeviceResponseDTO mapToResponse(Device device) {
        return DeviceResponseDTO.builder()
                .id(device.getId())
                .description(device.getDescription())
                .address(device.getAddress())
                .maxHourlyConsumption(device.getMaxHourlyConsumption())
                .userId(device.getUserId())
                .build();
    }
}
