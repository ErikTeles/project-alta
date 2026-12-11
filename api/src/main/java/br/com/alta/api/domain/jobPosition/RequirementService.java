package br.com.alta.api.domain.jobPosition;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class RequirementService {

    private final RequirementRepository requirementRepository;

    public RequirementService(RequirementRepository requirementRepository) {
        this.requirementRepository = requirementRepository;
    }

    @Transactional
    public RequirementResponseDTO create(CreateRequirementDTO dto) {
        if (requirementRepository.existsByNameIgnoreCase(dto.name())) {
            throw new IllegalArgumentException("Já existe um requisito com esse nome.");
        }

        Requirement requirement = new Requirement(dto.name(), dto.description());
        return toResponseDTO(requirementRepository.save(requirement));
    }

    @Transactional(readOnly = true)
    public List<RequirementResponseDTO> findAll() {
        return requirementRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public RequirementResponseDTO findById(UUID id) {
        return toResponseDTO(getOrThrow(id));
    }

    @Transactional
    public RequirementResponseDTO update(UUID id, UpdateRequirementDTO dto) {
    Requirement requirement = getOrThrow(id);

    if (requirementRepository.existsByNameIgnoreCaseAndIdNot(dto.name(), id)) {
        throw new IllegalArgumentException("Já existe um requisito com esse nome.");
    }

    requirement.update(dto.name(), dto.description());
    return toResponseDTO(requirement);
    }

    @Transactional
    public void delete(UUID id) {
      Requirement requirement = getOrThrow(id);

    if (requirementRepository.isLinkedToJobPosition(id)) {
        throw new IllegalStateException("O requisito está associado a um ou mais cargos e não pode ser excluído.");
    }

    requirementRepository.delete(requirement);
}

    private Requirement getOrThrow(UUID id) {
        return requirementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Requisito não encontrado."));
    }

    private RequirementResponseDTO toResponseDTO(Requirement requirement) {
        return new RequirementResponseDTO(
                requirement.getId(),
                requirement.getName(),
                requirement.getDescription());
    }
}