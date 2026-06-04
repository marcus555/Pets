package com.marcosmachorro.techtest.petsapi.business.service;

import com.marcosmachorro.techtest.petsapi.data.dto.request.PetRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetCreatedResponseDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetResponseDto;

public interface PetService {

    PetResponseDto getPetById(Long petId);

    PetCreatedResponseDto createPet(PetRequestDto request);
}
