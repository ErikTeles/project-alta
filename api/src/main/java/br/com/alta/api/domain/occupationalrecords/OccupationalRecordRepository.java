package br.com.alta.api.domain.occupationalrecords;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface OccupationalRecordRepository extends JpaRepository<OccupationalRecord, UUID> {

    boolean existsByEmployeeId(UUID employeeId);

    boolean existsByTrainingId(UUID trainingId);

    boolean existsByEmployeeTrainingId(UUID employeeTrainingId);

    @Query("""
            select distinct r.id
            from OccupationalRecord o
            join o.employee e
            join o.training t
            join t.requirements r
            where e.user.id = :userId
              and o.recordType = :recordType
              and r.type = :requirementType
              and (o.expirationDate is null or o.expirationDate >= :today)
            """)
    Set<UUID> findSatisfiedRequirementIds(
            @Param("userId") UUID userId,
            @Param("recordType") RecordType recordType,
            @Param("requirementType") RecordType requirementType,
            @Param("today") LocalDate today
    );

    @Query("""
            select distinct o
            from OccupationalRecord o
            join fetch o.employee e
            join fetch e.user u
            left join fetch o.training t
            left join fetch t.requirements tr
            left join fetch o.requirement req
            where u.id in :userIds
              and o.recordType = :recordType
            """)
    List<OccupationalRecord> findAllForExpirationByUserIdsAndRecordType(
            @Param("userIds") Collection<UUID> userIds,
            @Param("recordType") RecordType recordType
    );
}
