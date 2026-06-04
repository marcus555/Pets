package com.marcosmachorro.techtest.petsapi.data.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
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
@Schema(description = "Request body used to create a pet in Swagger Petstore")
public class PetRequestDto {

    @NotNull
    @Positive
    @Max(999999999999L)
    @Schema(
            description = "Positive pet identifier",
            example = "10000023",
            minimum = "1",
            maximum = "999999999999",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Pattern(regexp = "available|pending|sold")
    @Schema(
            description = "Pet status accepted by Swagger Petstore",
            example = "available",
            maxLength = 20,
            allowableValues = {"available", "pending", "sold"},
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String status;

    @NotBlank
    @Size(max = 100)
    @Schema(
            description = "Pet name",
            example = "testingPet1",
            maxLength = 100,
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
}
