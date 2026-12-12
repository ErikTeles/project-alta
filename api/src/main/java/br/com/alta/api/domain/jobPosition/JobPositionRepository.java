package br.com.alta.api.domain.jobPosition;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JobPositionRepository extends JpaRepository<JobPosition, UUID> {
    boolean existsByNameIgnoreCase(String name);
}