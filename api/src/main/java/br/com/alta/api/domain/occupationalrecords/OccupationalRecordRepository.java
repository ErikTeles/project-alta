package br.com.alta.api.domain.occupationalrecords;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OccupationalRecordRepository extends JpaRepository<OccupationalRecord, UUID> {

    boolean existsByEmployeeId(UUID employeeId);
}
