package com.marcosmachorro.techtest.petsapi.business.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.marcosmachorro.techtest.petsapi.business.service.OwnerService;
import com.marcosmachorro.techtest.petsapi.common.exception.OwnerNotFoundException;
import com.marcosmachorro.techtest.petsapi.data.dto.request.OwnerRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.OwnerResponseDto;
import com.marcosmachorro.techtest.petsapi.data.entity.OwnerEntity;
import com.marcosmachorro.techtest.petsapi.data.mapper.OwnerMapper;
import com.marcosmachorro.techtest.petsapi.data.model.OwnerModel;
import com.marcosmachorro.techtest.petsapi.data.repository.OwnerRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class OwnerServiceImpl implements OwnerService {

    private final OwnerRepository ownerRepository;
    private final OwnerMapper ownerMapper;

    @Override
    @Transactional(readOnly = true)
    public OwnerResponseDto getOwnerById(Long ownerId) {
        log.info("Getting owner by id: {}", ownerId);

        OwnerEntity ownerEntity = ownerRepository.findById(ownerId)
                .orElseThrow(() -> new OwnerNotFoundException("Owner not found with id: " + ownerId));
        OwnerModel ownerModel = ownerMapper.toOwnerModel(ownerEntity);

        log.info("Owner found with id: {}", ownerModel.getId());
        return ownerMapper.toOwnerResponseDto(ownerModel);
    }

    @Override
    @Transactional
    public OwnerResponseDto createOwner(OwnerRequestDto request) {
        log.info("Creating owner with email: {}", request.getEmail());

        OwnerEntity ownerEntity = ownerMapper.toOwnerEntity(request);
        OwnerEntity savedOwnerEntity = ownerRepository.save(ownerEntity);
        OwnerModel ownerModel = ownerMapper.toOwnerModel(savedOwnerEntity);

        log.info("Owner created with id: {}", ownerModel.getId());
        return ownerMapper.toOwnerResponseDto(ownerModel);
    }
}
