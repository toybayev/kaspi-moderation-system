package kz.kaspi.enrichmentservice.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientData {


    private String clientId;

    private String name;


    private String email;


    private String phone;


    private Boolean vipStatus;


    private String riskLevel;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
