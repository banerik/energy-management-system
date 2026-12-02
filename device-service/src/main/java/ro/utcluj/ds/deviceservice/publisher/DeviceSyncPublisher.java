package ro.utcluj.ds.deviceservice.publisher;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ro.utcluj.ds.deviceservice.dto.DeviceSyncMessageDTO;
import ro.utcluj.ds.deviceservice.entity.Device;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeviceSyncPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.sync:sync_exchange}")
    private String syncExchange;

    public void publishDeviceCreated(Device device) {
        publish("CREATE", device.getId(), device.getUserId(), device.getDescription(), device.getMaxHourlyConsumption());
    }

    public void publishDeviceUpdated(Device device) {
        publish("UPDATE", device.getId(), device.getUserId(), device.getDescription(), device.getMaxHourlyConsumption());
    }

    public void publishDeviceAssigned(Device device) {
        publish("ASSIGN", device.getId(), device.getUserId(), device.getDescription(), device.getMaxHourlyConsumption());
    }

    public void publishDeviceDeleted(UUID deviceId) {
        publish("DELETE", deviceId, null, null, null);
    }

    private void publish(String action, UUID deviceId, UUID userId, String description, Double maxHourlyConsumption) {
        try {
            DeviceSyncMessageDTO dto = DeviceSyncMessageDTO.builder()
                    .action(action)
                    .deviceId(deviceId)
                    .userId(userId)
                    .description(description)
                    .maxHourlyConsumption(maxHourlyConsumption)
                    .build();
            rabbitTemplate.convertAndSend(syncExchange, "sync.device", dto);
            log.info("Published device sync event: action={}, deviceId={}, userId={}", action, deviceId, userId);
        } catch (Exception e) {
            log.error("Failed to publish device sync event: {}", e.getMessage(), e);
        }
    }
}
