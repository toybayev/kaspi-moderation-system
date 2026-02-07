package kz.lab.clientservice.dto;

import kz.lab.clientservice.entity.Client;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientResponse {


    private String clientId;


    private String name;

    private String email;


    private String phone;


    private Boolean vipStatus;


    private String riskLevel;


    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;


    public static ClientResponse fromEntity(Client client) {
        return ClientResponse.builder()
                .clientId(client.getClientId())
                .name(client.getName())
                .email(client.getEmail())
                .phone(client.getPhone())
                .vipStatus(client.getVipStatus())
                .riskLevel(client.getRiskLevel())
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .build();
    }
}
