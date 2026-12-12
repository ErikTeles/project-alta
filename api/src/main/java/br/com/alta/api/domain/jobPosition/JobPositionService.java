package br.com.alta.api.domain.jobPosition;

import br.com.alta.api.domain.employee.EmployeeRepository;
import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobPositionService {
    private final JobPositionRepository jobPositionRepository;
    private final EmployeeRepository employeeRepository;
    private final JobPositionMapper jobPositionMapper;

    @Transactional(readOnly = true)
    public List<JobPosition> findAll() {
        return jobPositionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public JobPosition findById(UUID id) {
        return jobPositionRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Cargo com ID " + id + " não encontrado."));
    }

    @Transactional
    public JobPosition create(CreateJobPositionDTO dto) {
        if (jobPositionRepository.existsByNameIgnoreCase(dto.name())) {
            throw new ConstraintException("Já existe um cargo com este nome.");
        }

        JobPosition jobPosition = jobPositionMapper.toEntity(dto);

        return jobPositionRepository.save(jobPosition);
    }

    @Transactional
    public JobPosition update(UUID id, CreateJobPositionDTO dto) {
        JobPosition jobPosition = findById(id);

        boolean nameChanged = !jobPosition.getName().equalsIgnoreCase(dto.name());

        if (nameChanged && jobPositionRepository.existsByNameIgnoreCase(dto.name())) {
            throw new ConstraintException("Já existe um cargo com este nome.");
        }

        jobPositionMapper.updateEntity(dto, jobPosition);

        return jobPosition;
    }

    @Transactional
    public void delete(UUID id) {
        JobPosition jobPosition = findById(id);

        if (employeeRepository.existsByJobPositionId(id)) {
            throw new ConstraintException("Não é possível excluir um cargo associado a funcionários.");
        }

        jobPositionRepository.delete(jobPosition);
    }
}