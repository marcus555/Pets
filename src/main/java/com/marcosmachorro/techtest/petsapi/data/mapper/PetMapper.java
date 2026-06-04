package com.marcosmachorro.techtest.petsapi.data.mapper;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.stereotype.Component;

import com.marcosmachorro.techtest.petsapi.data.dto.external.PetstorePetDto;
import com.marcosmachorro.techtest.petsapi.data.dto.request.PetRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetCreatedResponseDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetResponseDto;
import com.marcosmachorro.techtest.petsapi.data.model.PetModel;

@Component
public class PetMapper {

    public PetstorePetDto toPetstorePetDto(PetRequestDto request) {
        return PetstorePetDto.builder()
                .id(request.getId())
                .name(request.getName())
                .photoUrls(List.of())
                .status(request.getStatus())
                .build();
    }

    public PetModel toPetModel(PetstorePetDto externalPet) {
        return PetModel.builder()
                .id(externalPet.getId())
                .name(externalPet.getName())
                .status(externalPet.getStatus())
                .build();
    }

    public PetResponseDto toPetResponseDto(PetModel petModel) {
        return PetResponseDto.builder()
                .id(petModel.getId())
                .name(petModel.getName())
                .status(petModel.getStatus())
                .build();
    }

    public PetCreatedResponseDto toPetCreatedResponseDto(
            String transactionId,
            OffsetDateTime dateCreated,
            Boolean status,
            String name) {

        return PetCreatedResponseDto.builder()
                .transactionId(transactionId)
                .dateCreated(dateCreated)
                .status(status)
                .name(name)
                .build();
    }
}
