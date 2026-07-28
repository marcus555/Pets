package com.marcosmachorro.techtest.petsapi.business.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.marcosmachorro.techtest.petsapi.business.service.impl.OwnerServiceImpl;
import com.marcosmachorro.techtest.petsapi.common.exception.OwnerNotFoundException;
import com.marcosmachorro.techtest.petsapi.data.dto.request.OwnerRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.OwnerResponseDto;
import com.marcosmachorro.techtest.petsapi.data.entity.OwnerEntity;
import com.marcosmachorro.techtest.petsapi.data.mapper.OwnerMapper;
import com.marcosmachorro.techtest.petsapi.data.repository.OwnerRepository;

class OwnerServiceImplTest {

    private OwnerRepository ownerRepository;
    private OwnerService ownerService;

    @BeforeEach
    void setUp() {
        ownerRepository = Mockito.mock(OwnerRepository.class);
        ownerService = new OwnerServiceImpl(ownerRepository, new OwnerMapper());
    }

    @Test
    void getOwnerByIdReturnsOwnerResponse() {
        OwnerEntity ownerEntity = OwnerEntity.builder()
                .id(1L)
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .phone("+525512345678")
                .build();

        when(ownerRepository.findById(1L)).thenReturn(Optional.of(ownerEntity));

        OwnerResponseDto response = ownerService.getOwnerById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Jane Doe");
        assertThat(response.getEmail()).isEqualTo("jane.doe@example.com");
        assertThat(response.getPhone()).isEqualTo("+525512345678");
        verify(ownerRepository).findById(1L);
    }

    @Test
    void getOwnerByIdThrowsOwnerNotFoundExceptionWhenOwnerDoesNotExist() {
        when(ownerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ownerService.getOwnerById(999L))
                .isInstanceOf(OwnerNotFoundException.class)
                .hasMessage("Owner not found with id: 999");
    }

    @Test
    void createOwnerPersistsAndReturnsOwnerResponse() {
        OwnerRequestDto request = OwnerRequestDto.builder()
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .phone("+525512345678")
                .build();
        OwnerEntity savedOwnerEntity = OwnerEntity.builder()
                .id(1L)
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .phone("+525512345678")
                .build();

        when(ownerRepository.save(Mockito.any(OwnerEntity.class))).thenReturn(savedOwnerEntity);

        OwnerResponseDto response = ownerService.createOwner(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Jane Doe");
        assertThat(response.getEmail()).isEqualTo("jane.doe@example.com");
        assertThat(response.getPhone()).isEqualTo("+525512345678");
        verify(ownerRepository).save(Mockito.argThat(ownerEntity ->
                ownerEntity.getName().equals("Jane Doe")
                        && ownerEntity.getEmail().equals("jane.doe@example.com")
                        && ownerEntity.getPhone().equals("+525512345678")));
    }
}
