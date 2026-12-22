package br.com.alta.api.domain.instructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface InstructorRepository extends JpaRepository<Instructor, UUID> {

    boolean existsByCpf(String cpf);

    boolean existsByEmail(String email);

    @Query("""
            select i from Instructor i
            where (
                    :namePattern is null
                    or lower(i.name) like :namePattern
                    or (:cpfPattern is not null and i.cpf like :cpfPattern)
            )
            """)
    Page<Instructor> search(
            @Param("namePattern") String namePattern,
            @Param("cpfPattern") String cpfPattern,
            Pageable pageable
    );
}
