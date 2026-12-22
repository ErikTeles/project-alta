package br.com.alta.api.domain.instructor;

import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InstructorService {
    private static final Set<String> ALLOWED_SORTS = Set.of("name", "email", "specialization", "cpf");

    private final InstructorRepository instructorRepository;
    private final InstructorMapper instructorMapper;

    @Transactional(readOnly = true)
    public Page<InstructorSummaryDTO> findPage(String q, Pageable pageable) {
        Pageable safePageable = sanitizePageable(pageable);
        return instructorRepository.search(namePattern(q), cpfPattern(q), safePageable)
                .map(instructorMapper::toSummaryDTO);
    }

    @Transactional(readOnly = true)
    public Instructor findById(UUID id) {
        return instructorRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Instrutor com ID " + id + " não encontrado."));
    }

    @Transactional
    public Instructor create(InstructorCreateRequestDTO dto) {
        if (instructorRepository.existsByCpf(dto.cpf())) {
            throw new ConstraintException("Já existe um instrutor cadastrado com este CPF.");
        }
        if (instructorRepository.existsByEmail(dto.email().trim())) {
            throw new ConstraintException("Já existe um instrutor cadastrado com este e-mail.");
        }

        return instructorRepository.save(instructorMapper.toEntity(dto));
    }

    private Pageable sanitizePageable(Pageable pageable) {
        Sort safeSort = Sort.unsorted();
        for (Sort.Order order : pageable.getSort()) {
            String property = order.getProperty();
            if (ALLOWED_SORTS.contains(property)) {
                safeSort = safeSort.and(Sort.by(order.getDirection(), property));
            }
        }

        if (safeSort.isUnsorted()) {
            safeSort = Sort.by(Sort.Direction.ASC, "name");
        }

        int size = pageable.getPageSize() <= 0 ? 20 : Math.min(pageable.getPageSize(), 100);
        int page = Math.max(pageable.getPageNumber(), 0);
        return PageRequest.of(page, size, safeSort);
    }

    private String namePattern(String q) {
        if (q == null || q.isBlank()) {
            return null;
        }
        return "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
    }

    private String cpfPattern(String q) {
        if (q == null) {
            return null;
        }
        String digits = q.replaceAll("\\D", "");
        if (digits.isEmpty()) {
            return null;
        }
        return "%" + digits + "%";
    }
}
