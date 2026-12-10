package br.com.alta.api.domain.jobPosition;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RequirementRepository extends JpaRepository<Requirement, UUID> {
    boolean existsByNameIgnoreCase(String name);
}