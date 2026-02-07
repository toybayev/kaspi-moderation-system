package kz.lab.clientservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientRequest {


    @NotBlank(message = "Client ID не может быть пустым")
    private String clientId;


    @NotBlank(message = "Имя клиента не может быть пустым")
    private String name;


    @NotBlank(message = "Email не может быть пустым")
    @Email(message = "Некорректный формат email")
    private String email;


    @Pattern(
            regexp = "^\\+7\\d{10}$",
            message = "Телефон должен быть в формате +7XXXXXXXXXX"
    )
    private String phone;


    private Boolean vipStatus;


    @Pattern(
            regexp = "^(low|medium|high)$",
            message = "Risk level должен быть: low, medium или high"
    )
    private String riskLevel;
}
