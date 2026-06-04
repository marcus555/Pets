package com.marcosmachorro.techtest.petsapi.data.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

import com.marcosmachorro.techtest.petsapi.data.dto.external.PetstorePetDto;
import com.marcosmachorro.techtest.petsapi.data.dto.request.PetRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetCreatedResponseDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetResponseDto;
import com.marcosmachorro.techtest.petsapi.data.model.PetModel;

class PetMapperTest {

    private final PetMapper petMapper = new PetMapper();

    @Test
    void toPetstorePetDtoMapsRequestFields() {
        PetRequestDto request = PetRequestDto.builder()
                .id(10000023L)
                .name("testingPet1")
                .status("available")
                .build();

        PetstorePetDto externalPet = petMapper.toPetstorePetDto(request);

        assertThat(externalPet.getId()).isEqualTo(10000023L);
        assertThat(externalPet.getName()).isEqualTo("testingPet1");
        assertThat(externalPet.getPhotoUrls()).isEmpty();
        assertThat(externalPet.getStatus()).isEqualTo("available");
    }

    @Test
    void toPetModelMapsExternalFields() {
        PetstorePetDto externalPet = PetstorePetDto.builder()
                .id(10000023L)
                .name("testingPet")
                .status("available")
                .build();

        PetModel petModel = petMapper.toPetModel(externalPet);

        assertThat(petModel.getId()).isEqualTo(10000023L);
        assertThat(petModel.getName()).isEqualTo("testingPet");
        assertThat(petModel.getStatus()).isEqualTo("available");
    }

    @Test
    void toPetResponseDtoMapsModelFields() {
        PetModel petModel = PetModel.builder()
                .id(10000023L)
                .name("testingPet")
                .status("available")
                .build();

        PetResponseDto response = petMapper.toPetResponseDto(petModel);

        assertThat(response.getId()).isEqualTo(10000023L);
        assertThat(response.getName()).isEqualTo("testingPet");
        assertThat(response.getStatus()).isEqualTo("available");
    }

    @Test
    void toPetCreatedResponseDtoMapsServiceMetadata() {
        OffsetDateTime dateCreated = OffsetDateTime.parse("2026-06-04T21:30:00-06:00");

        PetCreatedResponseDto response = petMapper.toPetCreatedResponseDto(
                "550e8400-e29b-41d4-a716-446655440000",
                dateCreated,
                true,
                "testingPet1");

        assertThat(response.getTransactionId()).isEqualTo("550e8400-e29b-41d4-a716-446655440000");
        assertThat(response.getDateCreated()).isEqualTo(dateCreated);
        assertThat(response.getStatus()).isTrue();
        assertThat(response.getName()).isEqualTo("testingPet1");
    }
}
