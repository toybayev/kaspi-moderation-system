package kz.kaspi.appealproducer.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAppealResponse {


    private String appealId;


    private String status;

    private String message;
}
