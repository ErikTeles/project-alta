package br.com.alta.api.domain.training;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TrainingSessionRepository extends JpaRepository<TrainingSession, UUID> {
    boolean existsByTrainingId(UUID trainingId);
}
