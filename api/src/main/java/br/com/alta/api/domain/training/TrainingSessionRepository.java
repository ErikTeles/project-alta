package br.com.alta.api.domain.training;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrainingSessionRepository extends JpaRepository<TrainingSession, UUID> {
    boolean existsByTrainingId(UUID trainingId);

    @Override
    @EntityGraph(attributePaths = {"training", "instructors"})
    Optional<TrainingSession> findById(UUID id);

    @EntityGraph(attributePaths = {"training", "instructors"})
    @Query("""
            select distinct s from TrainingSession s
            where s.date >= :start and s.date <= :end
            order by s.date asc, s.startTime asc
            """)
    List<TrainingSession> findAllByPeriod(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
