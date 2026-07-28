package com.marcosmachorro.techtest.petsapi.data.mapper;

import org.springframework.stereotype.Component;

import com.marcosmachorro.techtest.petsapi.data.dto.request.OwnerRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.OwnerResponseDto;
import com.marcosmachorro.techtest.petsapi.data.entity.OwnerEntity;
import com.marcosmachorro.techtest.petsapi.data.model.OwnerModel;

@Component
public class OwnerMapper {

    public OwnerEntity toOwnerEntity(OwnerRequestDto request) {
        return OwnerEntity.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();
    }

    public OwnerModel toOwnerModel(OwnerEntity ownerEntity) {
        return OwnerModel.builder()
                .id(ownerEntity.getId())
                .name(ownerEntity.getName())
                .email(ownerEntity.getEmail())
                .phone(ownerEntity.getPhone())
                .build();
    }

    public OwnerResponseDto toOwnerResponseDto(OwnerModel ownerModel) {
        return OwnerResponseDto.builder()
                .id(ownerModel.getId())
                .name(ownerModel.getName())
                .email(ownerModel.getEmail())
                .phone(ownerModel.getPhone())
                .build();
    }
}
