package com.marcosmachorro.techtest.petsapi.business.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.marcosmachorro.techtest.petsapi.business.service.impl.PetServiceImpl;
import com.marcosmachorro.techtest.petsapi.data.dto.external.PetstorePetDto;
import com.marcosmachorro.techtest.petsapi.data.dto.request.PetRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetCreatedResponseDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetResponseDto;
import com.marcosmachorro.techtest.petsapi.data.mapper.PetMapper;
import com.marcosmachorro.techtest.petsapi.integration.petstore.PetstoreClient;

public class PetServiceImplTest {

    private PetstoreClient petstoreClient;
    private PetService petService;

    @BeforeEach
    void setUp() {
        petstoreClient = Mockito.mock(PetstoreClient.class);
        petService = new PetServiceImpl(petstoreClient, new PetMapper());
    }

    @Test
    void getPetByIdReturnsPetResponse() {
        PetstorePetDto externalPet = PetstorePetDto.builder()
                .id(10000023L)
                .name("testingPet")
                .status("available")
                .build();

        when(petstoreClient.getPetById(10000023L)).thenReturn(externalPet);

        PetResponseDto response = petService.getPetById(10000023L);

        assertThat(response.getId()).isEqualTo(10000023L);
        assertThat(response.getName()).isEqualTo("testingPet");
        assertThat(response.getStatus()).isEqualTo("available");
        verify(petstoreClient).getPetById(10000023L);
    }

    @Test
    void createPetReturnsTransactionalResponse() {
        PetRequestDto request = PetRequestDto.builder()
                .id(10000023L)
                .name("testingPet1")
                .status("available")
                .build();

        PetstorePetDto createdExternalPet = PetstorePetDto.builder()
                .id(10000023L)
                .name("testingPet1")
                .status("available")
                .build();

        when(petstoreClient.createPet(Mockito.any(PetstorePetDto.class))).thenReturn(createdExternalPet);

        OffsetDateTime beforeExecution = OffsetDateTime.now();
        PetCreatedResponseDto response = petService.createPet(request);
        OffsetDateTime afterExecution = OffsetDateTime.now();

        assertThat(response.getTransactionId()).isNotBlank();
        assertThatCodeIsUuid(response.getTransactionId());
        assertThat(response.getDateCreated()).isBetween(beforeExecution, afterExecution);
        assertThat(response.getStatus()).isTrue();
        assertThat(response.getName()).isEqualTo("testingPet1");
        verify(petstoreClient).createPet(Mockito.argThat(externalPet ->
                externalPet.getId().equals(10000023L)
                        && externalPet.getName().equals("testingPet1")
                        && externalPet.getStatus().equals("available")));
    }

    private void assertThatCodeIsUuid(String transactionId) {
        assertThat(UUID.fromString(transactionId).toString()).isEqualTo(transactionId);
    }
}
