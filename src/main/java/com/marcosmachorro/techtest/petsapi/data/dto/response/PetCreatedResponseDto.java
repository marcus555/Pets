package com.marcosmachorro.techtest.petsapi.data.dto.response;

import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PetCreatedResponseDto {

    private String transactionId;
    private OffsetDateTime dateCreated;
    private Boolean status;
    private String name;
}
