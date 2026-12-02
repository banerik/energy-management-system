package ro.utcluj.ds.monitoringservice.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ro.utcluj.ds.monitoringservice.dto.DeviceSyncMessageDTO;
import ro.utcluj.ds.monitoringservice.dto.UserSyncMessageDTO;
import ro.utcluj.ds.monitoringservice.service.MonitoringService;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@Slf4j
public class SyncConsumer {

    private final MonitoringService monitoringService;
    private final ObjectMapper objectMapper;

    @RabbitListener(queues = "${rabbitmq.queue.sync-monitoring:monitoring_sync_queue}")
    public void consumeSyncEvent(byte[] payload) {
        String messageJson = new String(payload, StandardCharsets.UTF_8);
        log.info("Received sync event from queue: {}", messageJson);
        try {
            JsonNode messageNode = objectMapper.readTree(messageJson);
            if (messageNode.has("deviceId") || (messageNode.has("entity") && "DEVICE".equalsIgnoreCase(messageNode.get("entity").asText()))) {
                DeviceSyncMessageDTO deviceSync = objectMapper.treeToValue(messageNode, DeviceSyncMessageDTO.class);
                monitoringService.processDeviceSync(deviceSync);
            } else if (messageNode.has("userId") || (messageNode.has("entity") && "USER".equalsIgnoreCase(messageNode.get("entity").asText()))) {
                UserSyncMessageDTO userSync = objectMapper.treeToValue(messageNode, UserSyncMessageDTO.class);
                monitoringService.processUserSync(userSync);
            } else {
                log.warn("Unknown sync message structure: {}", messageNode);
            }
        } catch (Exception e) {
            log.error("Failed to process sync event: {}", e.getMessage(), e);
        }
    }
}
