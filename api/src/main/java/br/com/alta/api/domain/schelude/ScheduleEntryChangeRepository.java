package br.com.alta.api.domain.schelude;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ScheduleEntryChangeRepository extends JpaRepository<ScheduleEntryChange, UUID> {
    boolean existsByOldShiftId(UUID oldShiftId);
}
