package com.marcosmachorro.techtest.petsapi.data.dto.external;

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
public class PetstorePetDto {

    private Long id;
    private String name;
    private String status;
}
