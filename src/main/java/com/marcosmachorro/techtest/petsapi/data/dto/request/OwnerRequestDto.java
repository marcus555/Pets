package com.marcosmachorro.techtest.petsapi.data.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request body used to register a pet owner")
public class OwnerRequestDto {

    @NotBlank
    @Size(max = 100)
    @Schema(description = "Owner full name", example = "Jane Doe", maxLength = 100)
    private String name;

    @NotBlank
    @Email
    @Size(max = 150)
    @Schema(description = "Owner email", example = "jane.doe@example.com", maxLength = 150)
    private String email;

    @Size(max = 30)
    @Schema(description = "Owner phone number", example = "+525512345678", maxLength = 30)
    private String phone;
}
