package com.marcosmachorro.techtest.petsapi.integration.petstore;

import com.marcosmachorro.techtest.petsapi.data.dto.external.PetstorePetDto;

public interface PetstoreClient {

    PetstorePetDto getPetById(Long petId);

    PetstorePetDto createPet(PetstorePetDto petstorePet);
}
