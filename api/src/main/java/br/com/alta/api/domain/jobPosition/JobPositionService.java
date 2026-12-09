package br.com.alta.api.domain.jobPosition;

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

    @Transactional(readOnly = true)
    public List<JobPositionResponseDTO> findAll() {
        return jobPositionRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public JobPositionResponseDTO findById(UUID id) {
        return toResponseDTO(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public JobPosition findEntityById(UUID id) {
        return jobPositionRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Cargo com ID " + id + " não encontrado."));
    }

    @Transactional
    public JobPositionResponseDTO create(CreateJobPositionDTO dto) {
        if (jobPositionRepository.existsByNameIgnoreCase(dto.name())) {
            throw new ConstraintException("Já existe um cargo com este nome.");
        }

        JobPosition jobPosition = new JobPosition(dto.name(), dto.description());

        JobPosition saved = jobPositionRepository.save(jobPosition);

        return toResponseDTO(saved);
    }

    @Transactional
    public JobPositionResponseDTO update(UUID id, CreateJobPositionDTO dto) {
        JobPosition jobPosition = findEntityById(id);

        boolean nameChanged = !jobPosition.getName().equalsIgnoreCase(dto.name());

        if (nameChanged && jobPositionRepository.existsByNameIgnoreCase(dto.name())) {
            throw new ConstraintException("Já existe um cargo com este nome.");
        }

        jobPosition.update(dto.name(), dto.description());

        return toResponseDTO(jobPosition);
    }

    @Transactional
    public void delete(UUID id) {
        JobPosition jobPosition = findEntityById(id);

        jobPositionRepository.delete(jobPosition);
    }

    private JobPositionResponseDTO toResponseDTO(JobPosition jobPosition) {
        return new JobPositionResponseDTO(
                jobPosition.getId(),
                jobPosition.getName(),
                jobPosition.getDescription());
    }
}