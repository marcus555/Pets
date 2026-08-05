package com.marcosmachorro.techtest.petsapi.data.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Public response returned for a pet owner")
public class OwnerResponseDto {

    @Schema(description = "Owner identifier", example = "1")
    private Long id;

    @Schema(description = "Owner full name", example = "Jane Doe")
    private String name;

    @Schema(description = "Owner email", example = "jane.doe@example.com")
    private String email;

    @Schema(description = "Owner phone number", example = "+525512345678")
    private String phone;
}
