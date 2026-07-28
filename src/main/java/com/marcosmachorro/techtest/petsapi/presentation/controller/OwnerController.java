package com.marcosmachorro.techtest.petsapi.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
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

import com.marcosmachorro.techtest.petsapi.business.service.OwnerService;
import com.marcosmachorro.techtest.petsapi.common.exception.ErrorResponseDto;
import com.marcosmachorro.techtest.petsapi.data.dto.request.OwnerRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.OwnerResponseDto;

@RestController
@RequestMapping("/api/owners")
@RequiredArgsConstructor
@Validated
public class OwnerController {

    private final OwnerService ownerService;

    @Operation(summary = "Get owner by id", description = "Returns a registered pet owner")
    @ApiResponse(responseCode = "200", description = "Owner found")
    @ApiResponse(
            responseCode = "404",
            description = "Owner not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @GetMapping("/{ownerId}")
    public ResponseEntity<OwnerResponseDto> getOwnerById(
            @Parameter(description = "Positive owner identifier", example = "1", required = true)
            @Positive
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(ownerService.getOwnerById(ownerId));
    }

    @Operation(summary = "Create owner", description = "Registers a pet owner in the local database")
    @ApiResponse(responseCode = "201", description = "Owner created")
    @ApiResponse(
            responseCode = "400",
            description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @PostMapping
    public ResponseEntity<OwnerResponseDto> createOwner(@Valid @RequestBody OwnerRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ownerService.createOwner(request));
    }
}
