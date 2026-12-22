package br.com.alta.api.domain.occupationalrecords;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RecordTypeRepository extends JpaRepository<RecordType, UUID> {
    List<RecordType> findAllByOrderByNameAsc();
}
