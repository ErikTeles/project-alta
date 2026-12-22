package br.com.alta.api.domain.trainingmatrix;

import br.com.alta.api.domain.department.Department;
import br.com.alta.api.domain.department.DepartmentRepository;
import br.com.alta.api.domain.jobPosition.JobPosition;
import br.com.alta.api.domain.jobPosition.JobPositionRepository;
import br.com.alta.api.domain.training.Training;
import br.com.alta.api.domain.training.TrainingRepository;
import br.com.alta.api.domain.user.User;
import br.com.alta.api.domain.user.UserRepository;
import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MandatoryTrainingService {

    private final MandatoryTrainingRepository mandatoryTrainingRepository;
    private final TrainingRepository trainingRepository;
    private final DepartmentRepository departmentRepository;
    private final JobPositionRepository jobPositionRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<MandatoryTraining> findAll() {
        return mandatoryTrainingRepository.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public MandatoryTraining findById(UUID id) {
        return mandatoryTrainingRepository.findDetailedById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Obrigatoriedade com ID " + id + " não encontrada."));
    }

    @Transactional
    public MandatoryTraining create(MandatoryTrainingRequestDTO dto) {
        validateTarget(dto);

        MandatoryTraining entity = new MandatoryTraining();
        apply(dto, entity);

        return mandatoryTrainingRepository.save(entity);
    }

    @Transactional
    public MandatoryTraining update(UUID id, MandatoryTrainingRequestDTO dto) {
        validateTarget(dto);

        MandatoryTraining entity = findById(id);
        apply(dto, entity);

        return entity;
    }

    @Transactional
    public void delete(UUID id) {
        MandatoryTraining entity = findById(id);
        mandatoryTrainingRepository.delete(entity);
    }

    private void validateTarget(MandatoryTrainingRequestDTO dto) {
        if (!dto.appliesToAll() && dto.departmentId() == null && dto.jobPositionId() == null) {
            throw new ConstraintException(
                    "Defina 'todos os colaboradores' ou ao menos um departamento/cargo como público-alvo.");
        }
    }

    private void apply(MandatoryTrainingRequestDTO dto, MandatoryTraining entity) {
        Training training = trainingRepository.findById(dto.trainingId())
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Treinamento com ID " + dto.trainingId() + " não encontrado."));

        Department department = dto.departmentId() == null ? null : departmentRepository.findById(dto.departmentId())
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Departamento com ID " + dto.departmentId() + " não encontrado."));

        JobPosition jobPosition = dto.jobPositionId() == null ? null : jobPositionRepository.findById(dto.jobPositionId())
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Cargo com ID " + dto.jobPositionId() + " não encontrado."));

        User responsible = dto.responsibleUserId() == null ? null : userRepository.findById(dto.responsibleUserId())
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Usuário responsável com ID " + dto.responsibleUserId() + " não encontrado."));

        entity.setTraining(training);
        entity.setObjective(dto.objective());
        entity.setAudience(dto.audience());
        entity.setUnit(dto.unit());
        entity.setArea(dto.area());
        entity.setDepartment(department);
        entity.setJobPosition(jobPosition);
        entity.setAppliesToAll(dto.appliesToAll());
        entity.setValidityMonths(dto.validityMonths());
        entity.setRecyclingMonths(dto.recyclingMonths());
        entity.setMinWorkloadHours(dto.minWorkloadHours());
        entity.setResponsible(responsible);
        entity.setAlertDaysBefore(dto.alertDaysBefore());
        entity.setActive(dto.active());
    }
}
