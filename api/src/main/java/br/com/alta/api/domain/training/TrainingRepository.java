package br.com.alta.api.domain.training;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrainingRepository extends JpaRepository<Training, UUID> {
    boolean existsByNameIgnoreCase(String name);

    @Override
    List<Training> findAll();

    List<Training> findAllByActive(Boolean active);

    @Override
    Optional<Training> findById(UUID id);
}
