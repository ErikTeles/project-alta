package br.com.alta.api.domain.jobPosition;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface RequirementRepository extends JpaRepository<Requirement, UUID> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    @Query("select count(jpr) > 0 from JobPositionRequirement jpr where jpr.requirement.id = :requirementId")
    boolean isLinkedToJobPosition(@Param("requirementId") UUID requirementId);
}