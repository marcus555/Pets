package com.marcosmachorro.techtest.petsapi.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marcosmachorro.techtest.petsapi.data.entity.OwnerEntity;

public interface OwnerRepository extends JpaRepository<OwnerEntity, Long> {
}
