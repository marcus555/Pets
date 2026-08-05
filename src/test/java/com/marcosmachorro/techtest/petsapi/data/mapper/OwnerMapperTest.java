package com.marcosmachorro.techtest.petsapi.data.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.marcosmachorro.techtest.petsapi.data.dto.request.OwnerRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.OwnerResponseDto;
import com.marcosmachorro.techtest.petsapi.data.entity.OwnerEntity;
import com.marcosmachorro.techtest.petsapi.data.model.OwnerModel;

class OwnerMapperTest {

    private final OwnerMapper ownerMapper = new OwnerMapper();

    @Test
    void toOwnerEntityMapsRequestFields() {
        OwnerRequestDto request = OwnerRequestDto.builder()
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .phone("+525512345678")
                .build();

        OwnerEntity ownerEntity = ownerMapper.toOwnerEntity(request);

        assertThat(ownerEntity.getId()).isNull();
        assertThat(ownerEntity.getName()).isEqualTo("Jane Doe");
        assertThat(ownerEntity.getEmail()).isEqualTo("jane.doe@example.com");
        assertThat(ownerEntity.getPhone()).isEqualTo("+525512345678");
    }

    @Test
    void toOwnerModelMapsEntityFields() {
        OwnerEntity ownerEntity = OwnerEntity.builder()
                .id(1L)
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .phone("+525512345678")
                .build();

        OwnerModel ownerModel = ownerMapper.toOwnerModel(ownerEntity);

        assertThat(ownerModel.getId()).isEqualTo(1L);
        assertThat(ownerModel.getName()).isEqualTo("Jane Doe");
        assertThat(ownerModel.getEmail()).isEqualTo("jane.doe@example.com");
        assertThat(ownerModel.getPhone()).isEqualTo("+525512345678");
    }

    @Test
    void toOwnerResponseDtoMapsModelFields() {
        OwnerModel ownerModel = OwnerModel.builder()
                .id(1L)
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .phone("+525512345678")
                .build();

        OwnerResponseDto response = ownerMapper.toOwnerResponseDto(ownerModel);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Jane Doe");
        assertThat(response.getEmail()).isEqualTo("jane.doe@example.com");
        assertThat(response.getPhone()).isEqualTo("+525512345678");
    }
}
