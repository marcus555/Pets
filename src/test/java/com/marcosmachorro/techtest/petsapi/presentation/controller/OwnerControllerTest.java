package com.marcosmachorro.techtest.petsapi.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.marcosmachorro.techtest.petsapi.business.service.OwnerService;
import com.marcosmachorro.techtest.petsapi.common.exception.OwnerNotFoundException;
import com.marcosmachorro.techtest.petsapi.data.dto.request.OwnerRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.OwnerResponseDto;

@WebMvcTest(OwnerController.class)
class OwnerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OwnerService ownerService;

    @Test
    void getOwnerByIdReturnsOkResponse() throws Exception {
        OwnerResponseDto response = OwnerResponseDto.builder()
                .id(1L)
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .phone("+525512345678")
                .build();

        when(ownerService.getOwnerById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/owners/{ownerId}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Jane Doe"))
                .andExpect(jsonPath("$.email").value("jane.doe@example.com"))
                .andExpect(jsonPath("$.phone").value("+525512345678"));

        verify(ownerService).getOwnerById(1L);
    }

    @Test
    void createOwnerReturnsCreatedResponse() throws Exception {
        OwnerResponseDto response = OwnerResponseDto.builder()
                .id(1L)
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .phone("+525512345678")
                .build();

        when(ownerService.createOwner(any(OwnerRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/owners")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jane Doe",
                                  "email": "jane.doe@example.com",
                                  "phone": "+525512345678"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Jane Doe"))
                .andExpect(jsonPath("$.email").value("jane.doe@example.com"))
                .andExpect(jsonPath("$.phone").value("+525512345678"));

        verify(ownerService).createOwner(any(OwnerRequestDto.class));
    }

    @Test
    void createOwnerReturnsBadRequestWhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/owners")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "invalid-email",
                                  "phone": "+525512345678"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/owners"));
    }

    @Test
    void getOwnerByIdReturnsNotFoundWhenOwnerDoesNotExist() throws Exception {
        when(ownerService.getOwnerById(999L)).thenThrow(new OwnerNotFoundException("Owner not found with id: 999"));

        mockMvc.perform(get("/api/owners/{ownerId}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Owner not found with id: 999"))
                .andExpect(jsonPath("$.path").value("/api/owners/999"));

        verify(ownerService).getOwnerById(999L);
    }
}
