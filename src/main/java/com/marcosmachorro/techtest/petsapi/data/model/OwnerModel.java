package com.marcosmachorro.techtest.petsapi.data.model;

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
public class OwnerModel {

    private Long id;
    private String name;
    private String email;
    private String phone;
}
