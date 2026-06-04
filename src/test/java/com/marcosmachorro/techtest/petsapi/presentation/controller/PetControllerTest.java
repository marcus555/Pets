package com.marcosmachorro.techtest.petsapi.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.marcosmachorro.techtest.petsapi.business.service.PetService;
import com.marcosmachorro.techtest.petsapi.common.exception.PetNotFoundException;
import com.marcosmachorro.techtest.petsapi.data.dto.request.PetRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetCreatedResponseDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.PetResponseDto;

@WebMvcTest(PetController.class)
public class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PetService petService;

    @Test
    void getPetByIdReturnsOkResponse() throws Exception {
        PetResponseDto response = PetResponseDto.builder()
                .id(10000023L)
                .name("testingPet")
                .status("available")
                .build();

        when(petService.getPetById(10000023L)).thenReturn(response);

        mockMvc.perform(get("/api/pet/{petId}", 10000023L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10000023L))
                .andExpect(jsonPath("$.name").value("testingPet"))
                .andExpect(jsonPath("$.status").value("available"));

        verify(petService).getPetById(10000023L);
    }

    @Test
    void createPetReturnsCreatedResponse() throws Exception {
        OffsetDateTime dateCreated = OffsetDateTime.parse("2026-06-04T21:30:00-06:00");
        PetCreatedResponseDto response = PetCreatedResponseDto.builder()
                .transactionId("550e8400-e29b-41d4-a716-446655440000")
                .dateCreated(dateCreated)
                .status(true)
                .name("testingPet1")
                .build();

        when(petService.createPet(any(PetRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/pet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 10000023,
                                  "status": "available",
                                  "name": "testingPet1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").value("550e8400-e29b-41d4-a716-446655440000"))
                .andExpect(jsonPath("$.dateCreated").value("2026-06-04T21:30:00-06:00"))
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.name").value("testingPet1"));

        verify(petService).createPet(any(PetRequestDto.class));
    }

    @Test
    void createPetReturnsBadRequestWhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/pet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 0,
                                  "status": "",
                                  "name": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/pet"));
    }

    @Test
    void getPetByIdReturnsNotFoundWhenPetDoesNotExist() throws Exception {
        when(petService.getPetById(999L)).thenThrow(new PetNotFoundException("Pet not found with id: 999"));

        mockMvc.perform(get("/api/pet/{petId}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Pet not found with id: 999"))
                .andExpect(jsonPath("$.path").value("/api/pet/999"));

        verify(petService).getPetById(999L);
    }

    @Test
    void getPetByIdReturnsBadRequestWhenPathVariableIsInvalid() throws Exception {
        mockMvc.perform(get("/api/pet/{petId}", 0L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/pet/0"));
    }
}
