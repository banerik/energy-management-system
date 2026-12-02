package ro.utcluj.ds.monitoringservice.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UserSyncMessageDTO {

    private String action; // CREATE, UPDATE, DELETE
    private UUID userId;
    private String username;
}
