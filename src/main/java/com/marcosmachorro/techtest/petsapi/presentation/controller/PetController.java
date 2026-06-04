package com.marcosmachorro.techtest.petsapi.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.marcosmachorro.techtest.petsapi.business.service.PetService;
import com.marcosmachorro.techtest.petsapi.data.dto.request.PetRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetCreatedResponseDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetResponseDto;

@RestController
@RequestMapping("/api/pet")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;

    @GetMapping("/{petId}")
    public ResponseEntity<PetResponseDto> getPetById(@PathVariable Long petId) {
        return ResponseEntity.ok(petService.getPetById(petId));
    }

    @PostMapping
    public ResponseEntity<PetCreatedResponseDto> createPet(@Valid @RequestBody PetRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(petService.createPet(request));
    }
}
