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
@Schema(description = "Public response returned when a pet is found")
public class PetResponseDto {

    @Schema(description = "Pet identifier", example = "10000023")
    private Long id;

    @Schema(description = "Pet name", example = "testingPet")
    private String name;

    @Schema(description = "Pet status", example = "available", allowableValues = {"available", "pending", "sold"})
    private String status;
}
