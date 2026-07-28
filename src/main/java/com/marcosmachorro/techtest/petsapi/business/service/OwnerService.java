package com.marcosmachorro.techtest.petsapi.business.service;

import com.marcosmachorro.techtest.petsapi.data.dto.request.OwnerRequestDto;
import com.marcosmachorro.techtest.petsapi.data.dto.response.OwnerResponseDto;

public interface OwnerService {

    OwnerResponseDto getOwnerById(Long ownerId);

    OwnerResponseDto createOwner(OwnerRequestDto request);
}
