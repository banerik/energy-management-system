package ro.utcluj.ds.monitoringservice.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ro.utcluj.ds.monitoringservice.dto.SensorMeasurementDTO;
import ro.utcluj.ds.monitoringservice.service.MonitoringService;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeviceDataConsumer {

    private final MonitoringService monitoringService;
    private final ObjectMapper objectMapper;

    @RabbitListener(queues = "${rabbitmq.queue.device-data:device_data_queue}")
    public void consumeDeviceData(byte[] payload) {
        String messageJson = new String(payload, StandardCharsets.UTF_8);
        log.info("Received sensor measurement from queue: {}", messageJson);
        try {
            SensorMeasurementDTO measurement = objectMapper.readValue(messageJson, SensorMeasurementDTO.class);
            monitoringService.recordMeasurement(measurement);
        } catch (Exception e) {
            log.error("Failed to process sensor measurement: {}", e.getMessage(), e);
        }
    }
}
