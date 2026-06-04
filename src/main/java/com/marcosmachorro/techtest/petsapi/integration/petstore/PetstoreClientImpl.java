package com.marcosmachorro.techtest.petsapi.integration.petstore;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.marcosmachorro.techtest.petsapi.common.exception.ExternalServiceException;
import com.marcosmachorro.techtest.petsapi.common.exception.PetNotFoundException;
import com.marcosmachorro.techtest.petsapi.data.dto.external.PetstorePetDto;

@Slf4j
@Component
@RequiredArgsConstructor
public class PetstoreClientImpl implements PetstoreClient {

    @SuppressWarnings("java:S1075")
    private static final String PET_BY_ID_PATH = "/pet/{petId}";
    private static final String PET_PATH = "/pet";

    private final RestClient petstoreRestClient;

    @Override
    public PetstorePetDto getPetById(Long petId) {
        try {
            return petstoreRestClient.get()
                    .uri(PET_BY_ID_PATH, petId)
                    .retrieve()
                    .body(PetstorePetDto.class);
        } catch (HttpClientErrorException.NotFound exception) {
            throw new PetNotFoundException("Pet not found with id: " + petId);
        } catch (RestClientResponseException exception) {
            log.warn("Petstore returned HTTP status {} while getting pet {}", exception.getStatusCode(), petId);
            throw new ExternalServiceException("Error getting pet from external service", exception);
        } catch (RestClientException exception) {
            log.warn("Petstore request failed while getting pet {}", petId);
            throw new ExternalServiceException("Error communicating with external service", exception);
        }
    }

    @Override
    public PetstorePetDto createPet(PetstorePetDto petstorePet) {
        try {
            return petstoreRestClient.post()
                    .uri(PET_PATH)
                    .body(petstorePet)
                    .retrieve()
                    .body(PetstorePetDto.class);
        } catch (RestClientResponseException exception) {
            log.warn("Petstore returned HTTP status {} while creating pet", exception.getStatusCode());
            throw new ExternalServiceException("Error creating pet in external service", exception);
        } catch (RestClientException exception) {
            log.warn("Petstore request failed while creating pet");
            throw new ExternalServiceException("Error communicating with external service", exception);
        }
    }
}
