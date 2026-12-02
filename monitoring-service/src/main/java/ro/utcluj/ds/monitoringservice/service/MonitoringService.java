package ro.utcluj.ds.monitoringservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utcluj.ds.monitoringservice.dto.*;
import ro.utcluj.ds.monitoringservice.entity.DeviceReference;
import ro.utcluj.ds.monitoringservice.entity.HourlyConsumption;
import ro.utcluj.ds.monitoringservice.repository.DeviceReferenceRepository;
import ro.utcluj.ds.monitoringservice.repository.HourlyConsumptionRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class MonitoringService {

    private final HourlyConsumptionRepository hourlyConsumptionRepository;
    private final DeviceReferenceRepository deviceReferenceRepository;

    @Transactional
    public void recordMeasurement(SensorMeasurementDTO dto) {
        if (dto.getDeviceId() == null || dto.getMeasurementValue() == null) {
            log.warn("Invalid measurement received, ignoring: {}", dto);
            return;
        }

        long timestamp = dto.getTimestamp() != null ? dto.getTimestamp() : System.currentTimeMillis();
        ZonedDateTime zdt = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault());
        LocalDate date = zdt.toLocalDate();
        int hour = zdt.getHour();

        Optional<HourlyConsumption> existingOpt = hourlyConsumptionRepository
                .findByDeviceIdAndDateAndHour(dto.getDeviceId(), date, hour);

        HourlyConsumption hourly;
        if (existingOpt.isPresent()) {
            hourly = existingOpt.get();
            double updated = Math.round((hourly.getTotalConsumption() + dto.getMeasurementValue()) * 1000.0) / 1000.0;
            hourly.setTotalConsumption(updated);
        } else {
            hourly = HourlyConsumption.builder()
                    .id(UUID.randomUUID())
                    .deviceId(dto.getDeviceId())
                    .date(date)
                    .hour(hour)
                    .totalConsumption(Math.round(dto.getMeasurementValue() * 1000.0) / 1000.0)
                    .build();
        }

        HourlyConsumption saved = hourlyConsumptionRepository.save(hourly);

        // Check if consumption exceeded maximum limit
        Optional<DeviceReference> devRefOpt = deviceReferenceRepository.findById(dto.getDeviceId());
        if (devRefOpt.isPresent()) {
            DeviceReference devRef = devRefOpt.get();
            if (devRef.getMaxHourlyConsumption() != null && saved.getTotalConsumption() > devRef.getMaxHourlyConsumption()) {
                log.warn("ALERT: Device {} exceeded max hourly consumption! Current: {} kWh, Max: {} kWh",
                        devRef.getDeviceId(), saved.getTotalConsumption(), devRef.getMaxHourlyConsumption());
            }
        }

        log.info("Recorded measurement for device {} on {} hour {}: total = {} kWh",
                dto.getDeviceId(), date, hour, saved.getTotalConsumption());
    }

    @Transactional(readOnly = true)
    public DailyConsumptionResponseDTO getDailyConsumption(UUID deviceId, LocalDate date) {
        List<HourlyConsumption> existingRecords = hourlyConsumptionRepository
                .findByDeviceIdAndDateCustom(deviceId, date);

        Map<Integer, Double> hourMap = new HashMap<>();
        for (HourlyConsumption r : existingRecords) {
            hourMap.put(r.getHour(), r.getTotalConsumption());
        }

        DeviceReference devRef = deviceReferenceRepository.findById(deviceId).orElse(null);
        Double maxHourly = devRef != null ? devRef.getMaxHourlyConsumption() : null;

        List<HourlyConsumptionDTO> hourlyData = new ArrayList<>();
        double dailyTotal = 0.0;

        for (int h = 0; h < 24; h++) {
            double value = hourMap.getOrDefault(h, 0.0);
            dailyTotal += value;
            boolean exceeded = maxHourly != null && value > maxHourly;

            hourlyData.add(HourlyConsumptionDTO.builder()
                    .hour(h)
                    .consumption(Math.round(value * 1000.0) / 1000.0)
                    .exceeded(exceeded)
                    .build());
        }

        return DailyConsumptionResponseDTO.builder()
                .deviceId(deviceId)
                .date(date)
                .maxHourlyConsumption(maxHourly)
                .totalDailyConsumption(Math.round(dailyTotal * 1000.0) / 1000.0)
                .hourlyData(hourlyData)
                .build();
    }

    @Transactional
    public void processDeviceSync(DeviceSyncMessageDTO sync) {
        log.info("Processing device sync event: {}", sync);
        if (sync.getDeviceId() == null) return;

        String action = sync.getAction() != null ? sync.getAction().toUpperCase() : "UPDATE";

        if ("DELETE".equals(action)) {
            deviceReferenceRepository.deleteById(sync.getDeviceId());
            log.info("Deleted device reference: {}", sync.getDeviceId());
            return;
        }

        DeviceReference ref = deviceReferenceRepository.findById(sync.getDeviceId())
                .orElseGet(() -> DeviceReference.builder().deviceId(sync.getDeviceId()).build());

        if (sync.getUserId() != null) {
            ref.setUserId(sync.getUserId());
        }
        if (sync.getDescription() != null) {
            ref.setDescription(sync.getDescription());
        }
        if (sync.getMaxHourlyConsumption() != null) {
            ref.setMaxHourlyConsumption(sync.getMaxHourlyConsumption());
        }

        deviceReferenceRepository.save(ref);
        log.info("Saved device reference: {}", ref);
    }

    @Transactional
    public void processUserSync(UserSyncMessageDTO sync) {
        log.info("Processing user sync event: {}", sync);
        if (sync.getUserId() == null) return;

        if ("DELETE".equalsIgnoreCase(sync.getAction())) {
            List<DeviceReference> userDevices = deviceReferenceRepository.findByUserIdCustom(sync.getUserId());
            for (DeviceReference dev : userDevices) {
                dev.setUserId(null);
                deviceReferenceRepository.save(dev);
            }
            log.info("Unassigned devices for deleted user {}", sync.getUserId());
        }
    }
}
