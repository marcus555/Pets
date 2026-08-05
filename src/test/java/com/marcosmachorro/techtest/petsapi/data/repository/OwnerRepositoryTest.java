package com.marcosmachorro.techtest.petsapi.data.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.marcosmachorro.techtest.petsapi.data.entity.OwnerEntity;

@DataJpaTest
class OwnerRepositoryTest {

    @Autowired
    private OwnerRepository ownerRepository;

    @Test
    void savePersistsOwner() {
        OwnerEntity ownerEntity = OwnerEntity.builder()
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .phone("+525512345678")
                .build();

        OwnerEntity savedOwnerEntity = ownerRepository.save(ownerEntity);

        assertThat(savedOwnerEntity.getId()).isNotNull();
        assertThat(savedOwnerEntity.getName()).isEqualTo("Jane Doe");
        assertThat(savedOwnerEntity.getEmail()).isEqualTo("jane.doe@example.com");
        assertThat(savedOwnerEntity.getPhone()).isEqualTo("+525512345678");
    }
}
