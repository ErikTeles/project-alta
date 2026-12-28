package br.com.alta.api.domain.training;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrainingRepository extends JpaRepository<Training, UUID> {
    boolean existsByNameIgnoreCase(String name);

    @Query("select count(t) > 0 from Training t join t.requirements r where r.id = :requirementId")
    boolean existsByRequirementsId(@Param("requirementId") UUID requirementId);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    @Override
    @EntityGraph(attributePaths = {"requirements"})
    List<Training> findAll();

    @EntityGraph(attributePaths = {"requirements"})
    List<Training> findAllByActive(Boolean active);

    @Override
    @EntityGraph(attributePaths = {"requirements"})
    Optional<Training> findById(UUID id);
}
