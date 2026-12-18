package br.com.alta.api.domain.training;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrainingRepository extends JpaRepository<Training, UUID> {
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    @Override
    @EntityGraph(attributePaths = "recordType")
    List<Training> findAll();

    @EntityGraph(attributePaths = "recordType")
    List<Training> findAllByActive(Boolean active);

    @Override
    @EntityGraph(attributePaths = "recordType")
    Optional<Training> findById(UUID id);
}
