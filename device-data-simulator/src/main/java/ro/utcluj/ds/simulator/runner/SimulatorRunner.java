package ro.utcluj.ds.simulator.runner;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ro.utcluj.ds.simulator.dto.SensorMeasurementDTO;
import ro.utcluj.ds.simulator.service.DataGenerationService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SimulatorRunner implements CommandLineRunner {

    private final RabbitTemplate rabbitTemplate;
    private final DataGenerationService dataGenerationService;

    @Value("${rabbitmq.queue.device-data:device_data_queue}")
    private String queueName;

    @Value("${simulator.device-id:d1111111-1111-1111-1111-111111111111}")
    private String deviceIdStr;

    @Value("${simulator.delay-ms:1000}")
    private long delayMs;

    @Value("${simulator.total-readings:144}")
    private int totalReadings;

    @Value("${simulator.start-hour:0}")
    private int startHour;

    @Override
    public void run(String... args) {
        log.info("Starting Device Data Simulator with target device: {}, delay: {} ms, total readings: {}",
                deviceIdStr, delayMs, totalReadings);

        UUID deviceId;
        try {
            deviceId = UUID.fromString(deviceIdStr.trim());
        } catch (IllegalArgumentException e) {
            log.error("Invalid UUID format for device-id: '{}'. Falling back to default UUID.", deviceIdStr);
            deviceId = UUID.fromString("d1111111-1111-1111-1111-111111111111");
        }

        LocalDateTime simulatedTime = LocalDate.now().atTime(Math.min(Math.max(startHour, 0), 23), 0);
        int count = 0;

        while (totalReadings <= 0 || count < totalReadings) {
            count++;

            double measurementValue = dataGenerationService.generateMeasurement(simulatedTime);
            long epochMillis = simulatedTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

            SensorMeasurementDTO measurement = SensorMeasurementDTO.builder()
                    .timestamp(epochMillis)
                    .deviceId(deviceId)
                    .measurementValue(measurementValue)
                    .build();

            try {
                rabbitTemplate.convertAndSend(queueName, measurement);
                log.info("[SIMULATOR] Reading #{}/{}: time={}, device={}, value={} kWh",
                        count, (totalReadings > 0 ? totalReadings : "inf"), simulatedTime, deviceId, measurementValue);
            } catch (Exception e) {
                log.error("[SIMULATOR] Failed to publish measurement to RabbitMQ queue {}: {}", queueName, e.getMessage());
            }

            simulatedTime = simulatedTime.plusMinutes(10);

            if (delayMs > 0) {
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("[SIMULATOR] Emission loop interrupted. Exiting.");
                    break;
                }
            }
        }

        log.info("[SIMULATOR] Simulation completed. Total {} readings transmitted successfully.", count);
    }
}
