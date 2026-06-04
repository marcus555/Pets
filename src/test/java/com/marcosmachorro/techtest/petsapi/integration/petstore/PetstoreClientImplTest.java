package com.marcosmachorro.techtest.petsapi.integration.petstore;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadGateway;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.marcosmachorro.techtest.petsapi.common.exception.ExternalServiceException;
import com.marcosmachorro.techtest.petsapi.common.exception.PetNotFoundException;
import com.marcosmachorro.techtest.petsapi.data.dto.external.PetstorePetDto;

class PetstoreClientImplTest {

    private MockRestServiceServer mockRestServiceServer;
    private PetstoreClient petstoreClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder restClientBuilder = RestClient.builder()
                .baseUrl("https://petstore.swagger.io/v2");

        mockRestServiceServer = MockRestServiceServer.bindTo(restClientBuilder).build();
        petstoreClient = new PetstoreClientImpl(restClientBuilder.build());
    }

    @Test
    void getPetByIdReturnsExternalPet() {
        mockRestServiceServer.expect(once(), requestTo("https://petstore.swagger.io/v2/pet/10000023"))
                .andExpect(method(GET))
                .andRespond(withSuccess("""
                        {
                          "id": 10000023,
                          "category": {
                            "id": 1,
                            "name": "dogs"
                          },
                          "name": "testingPet",
                          "photoUrls": [
                            "https://example.com/testing-pet.jpg"
                          ],
                          "tags": [
                            {
                              "id": 10,
                              "name": "friendly"
                            }
                          ],
                          "status": "available"
                        }
                        """, MediaType.APPLICATION_JSON));

        PetstorePetDto externalPet = petstoreClient.getPetById(10000023L);

        assertThat(externalPet.getId()).isEqualTo(10000023L);
        assertThat(externalPet.getCategory().getId()).isEqualTo(1L);
        assertThat(externalPet.getCategory().getName()).isEqualTo("dogs");
        assertThat(externalPet.getName()).isEqualTo("testingPet");
        assertThat(externalPet.getPhotoUrls()).containsExactly("https://example.com/testing-pet.jpg");
        assertThat(externalPet.getTags()).hasSize(1);
        assertThat(externalPet.getTags().get(0).getId()).isEqualTo(10L);
        assertThat(externalPet.getTags().get(0).getName()).isEqualTo("friendly");
        assertThat(externalPet.getStatus()).isEqualTo("available");
        mockRestServiceServer.verify();
    }

    @Test
    void createPetPostsExternalPetAndReturnsResponse() {
        PetstorePetDto petstorePet = PetstorePetDto.builder()
                .id(10000023L)
                .name("testingPet1")
                .photoUrls(List.of())
                .status("available")
                .build();

        mockRestServiceServer.expect(once(), requestTo("https://petstore.swagger.io/v2/pet"))
                .andExpect(method(POST))
                .andExpect(content().json("""
                        {
                          "id": 10000023,
                          "name": "testingPet1",
                          "photoUrls": [],
                          "status": "available"
                        }
                        """))
                .andRespond(withSuccess("""
                        {
                          "id": 10000023,
                          "name": "testingPet1",
                          "status": "available"
                        }
                        """, MediaType.APPLICATION_JSON));

        PetstorePetDto createdPet = petstoreClient.createPet(petstorePet);

        assertThat(createdPet.getId()).isEqualTo(10000023L);
        assertThat(createdPet.getName()).isEqualTo("testingPet1");
        assertThat(createdPet.getStatus()).isEqualTo("available");
        mockRestServiceServer.verify();
    }

    @Test
    void getPetByIdThrowsPetNotFoundExceptionWhenExternalPetDoesNotExist() {
        mockRestServiceServer.expect(once(), requestTo("https://petstore.swagger.io/v2/pet/999"))
                .andExpect(method(GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> petstoreClient.getPetById(999L))
                .isInstanceOf(PetNotFoundException.class)
                .hasMessage("Pet not found with id: 999");

        mockRestServiceServer.verify();
    }

    @Test
    void createPetThrowsExternalServiceExceptionWhenPetstoreFails() {
        PetstorePetDto petstorePet = PetstorePetDto.builder()
                .id(10000023L)
                .name("testingPet1")
                .photoUrls(List.of())
                .status("available")
                .build();

        mockRestServiceServer.expect(once(), requestTo("https://petstore.swagger.io/v2/pet"))
                .andExpect(method(POST))
                .andRespond(withBadGateway());

        assertThatThrownBy(() -> petstoreClient.createPet(petstorePet))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessage("Error creating pet in external service");

        mockRestServiceServer.verify();
    }
}
