package com.marcosmachorro.techtest.petsapi.business.service.impl;

import java.time.OffsetDateTime;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.marcosmachorro.techtest.petsapi.business.service.PetService;
import com.marcosmachorro.techtest.petsapi.data.dto.external.PetstorePetDto;
import com.marcosmachorro.techtest.petsapi.data.dto.request.PetRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetCreatedResponseDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetResponseDto;
import com.marcosmachorro.techtest.petsapi.data.mapper.PetMapper;
import com.marcosmachorro.techtest.petsapi.data.model.PetModel;
import com.marcosmachorro.techtest.petsapi.integration.petstore.PetstoreClient;

@Slf4j
@Service
@RequiredArgsConstructor
public class PetServiceImpl implements PetService {

    private final PetstoreClient petstoreClient;
    private final PetMapper petMapper;

    @Override
    public PetResponseDto getPetById(Long petId) {
        log.info("Getting pet by id: {}", petId);

        PetstorePetDto externalPet = petstoreClient.getPetById(petId);
        log.info("Petstore response received: {}", externalPet);

        PetModel petModel = petMapper.toPetModel(externalPet);

        log.info("Pet found with id: {}", petModel.getId());
        return petMapper.toPetResponseDto(petModel);
    }

    @Override
    public PetCreatedResponseDto createPet(PetRequestDto request) {
        log.info("Creating pet with id: {}", request.getId());

        PetstorePetDto petstorePet = petMapper.toPetstorePetDto(request);
        PetstorePetDto createdPet = petstoreClient.createPet(petstorePet);
        log.info("Petstore create response received: {}", createdPet);

        String transactionId = UUID.randomUUID().toString();
        OffsetDateTime dateCreated = OffsetDateTime.now();

        log.info("Pet created with id: {} and transactionId: {}", createdPet.getId(), transactionId);
        return petMapper.toPetCreatedResponseDto(
                transactionId,
                dateCreated,
                true,
                createdPet.getName());
    }
}
