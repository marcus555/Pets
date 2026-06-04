package com.marcosmachorro.techtest.petsapi.data.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PetRequestDtoValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validRequestDoesNotHaveConstraintViolations() {
        PetRequestDto request = PetRequestDto.builder()
                .id(10000023L)
                .name("testingPet1")
                .status("available")
                .build();

        Set<ConstraintViolation<PetRequestDto>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void invalidRequestHasExpectedConstraintViolations() {
        PetRequestDto request = PetRequestDto.builder()
                .id(0L)
                .name("")
                .status(" ")
                .build();

        Set<ConstraintViolation<PetRequestDto>> violations = validator.validate(request);

        assertThat(violations)
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("id", "name", "status");
    }

    @Test
    void invalidStatusHasConstraintViolation() {
        PetRequestDto request = PetRequestDto.builder()
                .id(10000023L)
                .name("testingPet1")
                .status("invalid")
                .build();

        Set<ConstraintViolation<PetRequestDto>> violations = validator.validate(request);

        assertThat(violations)
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("status");
    }
}
