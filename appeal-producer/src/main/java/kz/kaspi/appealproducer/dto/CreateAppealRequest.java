package kz.kaspi.appealproducer.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAppealRequest {


    @NotBlank(message = "Client ID не может быть пустым")
    private String clientId;


    @NotBlank(message = "Категория обращения не может быть пустой")
    @Pattern(
            regexp = "^(BILLING|COMPLAINT|ACCOUNT|INFO|OTHER)$",
            message = "Категория должна быть одной из: BILLING, COMPLAINT, ACCOUNT, INFO, OTHER"
    )
    private String category;


    @NotBlank(message = "Описание обращения не может быть пустым")
    @Size(
            min = 10,
            max = 1000,
            message = "Описание должно содержать от 10 до 1000 символов"
    )
    private String description;
}
