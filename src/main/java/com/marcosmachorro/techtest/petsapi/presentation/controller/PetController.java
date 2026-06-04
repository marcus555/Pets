package com.marcosmachorro.techtest.petsapi.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.marcosmachorro.techtest.petsapi.business.service.PetService;
import com.marcosmachorro.techtest.petsapi.common.exception.ErrorResponseDto;
import com.marcosmachorro.techtest.petsapi.data.dto.request.PetRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetCreatedResponseDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetResponseDto;

@RestController
@RequestMapping("/api/pet")
@RequiredArgsConstructor
@Validated
public class PetController {

    private final PetService petService;

    @Operation(summary = "Get pet by id", description = "Returns a pet from Swagger Petstore by its identifier")
    @ApiResponse(responseCode = "200", description = "Pet found")
    @ApiResponse(
            responseCode = "404",
            description = "Pet not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(
            responseCode = "502",
            description = "External service error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @GetMapping("/{petId}")
    public ResponseEntity<PetResponseDto> getPetById(
            @Parameter(description = "Positive pet identifier", example = "10000023", required = true)
            @Positive
            @Max(999999999999L)
            @PathVariable Long petId) {

        return ResponseEntity.ok(petService.getPetById(petId));
    }

    @Operation(summary = "Create pet", description = "Creates a pet in Swagger Petstore")
    @ApiResponse(responseCode = "201", description = "Pet created")
    @ApiResponse(
            responseCode = "400",
            description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(
            responseCode = "502",
            description = "External service error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @PostMapping
    public ResponseEntity<PetCreatedResponseDto> createPet(@Valid @RequestBody PetRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(petService.createPet(request));
    }
}
