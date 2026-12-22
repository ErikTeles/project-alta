package br.com.alta.api.domain.trainingmatrix;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MandatoryTrainingRepository extends JpaRepository<MandatoryTraining, UUID> {

    @Query("""
            select mt from MandatoryTraining mt
            join fetch mt.training t
            join fetch t.recordType rt
            left join fetch mt.department d
            left join fetch mt.jobPosition jp
            left join fetch mt.responsible r
            where mt.active = true
            """)
    List<MandatoryTraining> findAllActiveWithDetails();

    @Query("""
            select mt from MandatoryTraining mt
            join fetch mt.training t
            join fetch t.recordType rt
            left join fetch mt.department d
            left join fetch mt.jobPosition jp
            left join fetch mt.responsible r
            """)
    List<MandatoryTraining> findAllWithDetails();

    @Query("""
            select mt from MandatoryTraining mt
            join fetch mt.training t
            join fetch t.recordType rt
            left join fetch mt.department d
            left join fetch mt.jobPosition jp
            left join fetch mt.responsible r
            where mt.id = :id
            """)
    Optional<MandatoryTraining> findDetailedById(@org.springframework.data.repository.query.Param("id") UUID id);
}
