package ro.utcluj.ds.userservice.publisher;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ro.utcluj.ds.userservice.dto.UserSyncMessageDTO;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserSyncPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.sync:sync_exchange}")
    private String syncExchange;

    public void publishUserCreated(UUID userId, String username) {
        publish("CREATE", userId, username);
    }

    public void publishUserUpdated(UUID userId, String username) {
        publish("UPDATE", userId, username);
    }

    public void publishUserDeleted(UUID userId) {
        publish("DELETE", userId, null);
    }

    private void publish(String action, UUID userId, String username) {
        try {
            UserSyncMessageDTO dto = UserSyncMessageDTO.builder()
                    .action(action)
                    .userId(userId)
                    .username(username)
                    .build();
            rabbitTemplate.convertAndSend(syncExchange, "sync.user", dto);
            log.info("Published user sync event: action={}, userId={}, username={}", action, userId, username);
        } catch (Exception e) {
            log.error("Failed to publish user sync event: {}", e.getMessage(), e);
        }
    }
}
