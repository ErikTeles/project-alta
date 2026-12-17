package br.com.alta.api.domain.training;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface TrainingRepository extends JpaRepository<Training, UUID> {
    boolean existsByNameIgnoreCase(String name);

    @Query("select t from Training t join fetch t.recordType order by t.name")
    List<Training> findAllWithRecordType();
}
