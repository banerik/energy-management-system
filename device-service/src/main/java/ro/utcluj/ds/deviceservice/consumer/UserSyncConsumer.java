package ro.utcluj.ds.deviceservice.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.utcluj.ds.deviceservice.dto.UserSyncMessageDTO;
import ro.utcluj.ds.deviceservice.entity.Device;
import ro.utcluj.ds.deviceservice.entity.UserReference;
import ro.utcluj.ds.deviceservice.repository.DeviceRepository;
import ro.utcluj.ds.deviceservice.repository.UserReferenceRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserSyncConsumer {

    private final UserReferenceRepository userReferenceRepository;
    private final DeviceRepository deviceRepository;

    @RabbitListener(queues = "${rabbitmq.queue.sync-user:device_user_sync_queue}")
    @Transactional
    public void consumeUserSync(UserSyncMessageDTO message) {
        log.info("Received user synchronization event: {}", message);
        if (message == null || message.getUserId() == null) {
            log.warn("Invalid user sync message received, ignoring.");
            return;
        }

        String action = message.getAction() != null ? message.getAction().toUpperCase() : "CREATE";

        if ("DELETE".equals(action)) {
            // Delete user reference locally
            userReferenceRepository.deleteById(message.getUserId());

            // Unassign all devices assigned to this deleted user
            List<Device> userDevices = deviceRepository.findByUserIdCustom(message.getUserId());
            for (Device device : userDevices) {
                device.setUserId(null);
                deviceRepository.save(device);
            }
            log.info("Unassigned {} devices from deleted user {}", userDevices.size(), message.getUserId());
        } else {
            // CREATE or UPDATE: insert or update local UserReference
            UserReference ref = userReferenceRepository.findById(message.getUserId())
                    .orElseGet(() -> UserReference.builder().userId(message.getUserId()).build());
            ref.setUsername(message.getUsername());
            userReferenceRepository.save(ref);
            log.info("Saved local user reference: {}", ref);
        }
    }
}
