package br.com.alta.api.domain.training;

import br.com.alta.api.domain.occupationalrecords.OccupationalRecordRepository;
import br.com.alta.api.domain.occupationalrecords.RecordType;
import br.com.alta.api.domain.requirement.Requirement;
import br.com.alta.api.domain.requirement.RequirementRepository;
import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.DataIntegrityException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TrainingService {

    private final TrainingRepository trainingRepository;
    private final TrainingSessionRepository trainingSessionRepository;
    private final TrainingMapper trainingMapper;
    private final RequirementRepository requirementRepository;
    private final OccupationalRecordRepository occupationalRecordRepository;

    @Transactional(readOnly = true)
    public List<Training> findAll(Boolean active) {
        if (active == null) {
            return trainingRepository.findAll();
        }
        return trainingRepository.findAllByActive(active);
    }

    @Transactional(readOnly = true)
    public Training findById(UUID id) {
        return trainingRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Treinamento com ID " + id + " não encontrado."));
    }

    @Transactional
    public Training create(TrainingRequestDTO dto) {
        if (trainingRepository.existsByNameIgnoreCase(dto.name())) {
            throw new ConstraintException("Já existe um treinamento com esse nome.");
        }

        Training training = trainingMapper.toEntity(dto);
        training.getRequirements().addAll(resolveRequirements(dto.requirementIds()));

        return trainingRepository.save(training);
    }

    @Transactional
    public Training update(UUID id, TrainingRequestDTO dto) {
        Training training = findById(id);

        if (trainingRepository.existsByNameIgnoreCaseAndIdNot(dto.name(), id)) {
            throw new ConstraintException("Já existe um treinamento com esse nome.");
        }

        trainingMapper.updateEntity(dto, training);

        if (dto.requirementIds() != null) {
            Set<Requirement> requirements = resolveRequirements(dto.requirementIds());
            training.getRequirements().clear();
            training.getRequirements().addAll(requirements);
        }

        return trainingRepository.save(training);
    }

    @Transactional
    public void delete(UUID id) {
        Training training = findById(id);

        if (trainingSessionRepository.existsByTrainingId(id)) {
            throw new ConstraintException("O treinamento está vinculado a sessões e não pode ser excluído.");
        }
        if (occupationalRecordRepository.existsByTrainingId(id)) {
            throw new ConstraintException("O treinamento está vinculado a registros ocupacionais e não pode ser excluído.");
        }

        try {
            trainingRepository.delete(training);
            trainingRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException("Não foi possível excluir o treinamento porque ele recebeu vínculos durante uma operação concorrente.", e);
        }
    }

    private Set<Requirement> resolveRequirements(List<UUID> requirementIds) {
        if (requirementIds == null || requirementIds.isEmpty()) {
            return Set.of();
        }

        Set<UUID> uniqueIds = new LinkedHashSet<>();
        for (UUID id : requirementIds) {
            if (id == null) {
                throw new ConstraintException("Os IDs de requisitos não podem ser nulos.");
            }
            uniqueIds.add(id);
        }

        List<Requirement> requirements = requirementRepository.findAllById(uniqueIds);
        if (requirements.size() != uniqueIds.size()) {
            throw new ObjectNotFoundException("Um ou mais requisitos informados não foram encontrados.");
        }
        if (requirements.stream().anyMatch(requirement -> requirement.getType() != RecordType.TRAINING)) {
            throw new ConstraintException("Apenas requisitos do tipo TRAINING podem ser vinculados a treinamentos.");
        }

        return new HashSet<>(requirements);
    }
}
