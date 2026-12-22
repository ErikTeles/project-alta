package br.com.alta.api.domain.occupationalrecords;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface OccupationalRecordRepository extends JpaRepository<OccupationalRecord, UUID> {

    @Query("""
            select r from OccupationalRecord r
            join fetch r.employee e
            """)
    List<OccupationalRecord> findAllWithDetails();

    boolean existsByEmployeeId(UUID employeeId);
}
