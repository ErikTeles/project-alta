package br.com.alta.api.domain.requirement;

import br.com.alta.api.domain.training.TrainingRepository;
import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.DataIntegrityException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RequirementService {

    private final RequirementRepository requirementRepository;
    private final RequirementMapper requirementMapper;
    private final TrainingRepository trainingRepository;

    @Transactional(readOnly = true)
    public List<Requirement> findAll() {
        return requirementRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Requirement findById(UUID id) {
        return requirementRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Requisito com ID " + id + " não encontrado."));
    }

    @Transactional
    public Requirement create(RequirementRequestDTO dto) {
        if (requirementRepository.existsByNameIgnoreCase(dto.name())) {
            throw new ConstraintException("Já existe um requisito com esse nome.");
        }

        Requirement requirement = requirementMapper.toEntity(dto);
        return requirementRepository.save(requirement);
    }

    @Transactional
    public Requirement update(UUID id, RequirementRequestDTO dto) {
        Requirement requirement = findById(id);

        if (requirementRepository.existsByNameIgnoreCaseAndIdNot(dto.name(), id)) {
            throw new ConstraintException("Já existe um requisito com esse nome.");
        }

        if (dto.type() != null && dto.type() != requirement.getType()
                && trainingRepository.existsByRequirementsId(id)) {
            throw new ConstraintException("Não é possível alterar o tipo de um requisito vinculado a treinamentos.");
        }

        requirementMapper.updateEntity(dto, requirement);
        return requirement;
    }

    @Transactional
    public void delete(UUID id) {
        Requirement requirement = findById(id);

        if (requirementRepository.isLinkedToJobPosition(id)) {
            throw new ConstraintException("O requisito está associado a um ou mais cargos e não pode ser excluído.");
        }
        if (trainingRepository.existsByRequirementsId(id)) {
            throw new ConstraintException("O requisito está associado a treinamentos e não pode ser excluído.");
        }

        try {
            requirementRepository.delete(requirement);
            requirementRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException("Não foi possível excluir o requisito porque ele recebeu vínculos durante uma operação concorrente.", e);
        }
    }
}
