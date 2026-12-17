package br.com.alta.api.domain.employee;

import br.com.alta.api.domain.department.Department;
import br.com.alta.api.domain.department.DepartmentRepository;
import br.com.alta.api.domain.jobPosition.JobPosition;
import br.com.alta.api.domain.jobPosition.JobPositionRepository;
import br.com.alta.api.domain.occupationalrecords.OccupationalRecordRepository;
import br.com.alta.api.domain.schelude.ScheduleEntryRepository;
import br.com.alta.api.domain.training.EmployeeTrainingRepository;
import br.com.alta.api.domain.user.User;
import br.com.alta.api.domain.user.UserRepository;
import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final JobPositionRepository jobPositionRepository;
    private final ScheduleEntryRepository scheduleEntryRepository;
    private final EmployeeTrainingRepository employeeTrainingRepository;
    private final OccupationalRecordRepository occupationalRecordRepository;

    @Transactional(readOnly = true)
    public List<Employee> findAll(Boolean active, UUID userId, UUID departmentId, UUID jobPositionId) {
        if (userId != null) {
            return employeeRepository.findAllByUserId(userId);
        }
        if (departmentId != null) {
            return employeeRepository.findAllByDepartmentId(departmentId);
        }
        if (jobPositionId != null) {
            return employeeRepository.findAllByJobPositionId(jobPositionId);
        }
        if (active != null) {
            return employeeRepository.findAllByActive(active);
        }
        return employeeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Employee findById(UUID id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Funcionário com ID " + id + " não encontrado."));
    }

    @Transactional
    public Employee create(EmployeeCreateRequestDTO dto) {
        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new ObjectNotFoundException("Usuário com ID " + dto.userId() + " não encontrado."));

        if (employeeRepository.existsByUserIdAndActiveTrue(dto.userId())) {
            throw new ConstraintException("Já existe um registro de funcionário ativo para este usuário.");
        }

        Department department = departmentRepository.findById(dto.departmentId())
                .orElseThrow(() -> new ObjectNotFoundException("Departamento com ID " + dto.departmentId() + " não encontrado."));
        JobPosition jobPosition = jobPositionRepository.findById(dto.jobPositionId())
                .orElseThrow(() -> new ObjectNotFoundException("Cargo com ID " + dto.jobPositionId() + " não encontrado."));

        Employee employee = new Employee();
        employee.setUser(user);
        employee.setAdmissionDate(dto.admissionDate());
        employee.setTerminationDate(null);
        employee.setActive(true);
        employee.setDepartment(department);
        employee.setJobPosition(jobPosition);

        return employeeRepository.save(employee);
    }

    @Transactional
    public Employee update(UUID id, EmployeeUpdateRequestDTO dto) {
        Employee employee = findById(id);

        if (dto.terminationDate() != null && dto.terminationDate().isBefore(dto.admissionDate())) {
            throw new ConstraintException("A data de desligamento não pode ser anterior à data de admissão.");
        }
        if (Boolean.FALSE.equals(dto.active()) && dto.terminationDate() == null) {
            throw new ConstraintException("A data de desligamento é obrigatória ao inativar o funcionário.");
        }
        if (Boolean.TRUE.equals(dto.active())) {
            employeeRepository.findByUserIdAndActiveTrue(employee.getUser().getId()).ifPresent(currentActive -> {
                if (!currentActive.getId().equals(employee.getId())) {
                    throw new ConstraintException("Já existe outro registro ativo para este usuário.");
                }
            });
        }

        Department department = departmentRepository.findById(dto.departmentId())
                .orElseThrow(() -> new ObjectNotFoundException("Departamento com ID " + dto.departmentId() + " não encontrado."));
        JobPosition jobPosition = jobPositionRepository.findById(dto.jobPositionId())
                .orElseThrow(() -> new ObjectNotFoundException("Cargo com ID " + dto.jobPositionId() + " não encontrado."));

        employee.setAdmissionDate(dto.admissionDate());
        employee.setTerminationDate(dto.terminationDate());
        employee.setActive(dto.active());
        employee.setDepartment(department);
        employee.setJobPosition(jobPosition);

        return employeeRepository.save(employee);
    }

    @Transactional
    public Employee changeJobPosition(UUID id, EmployeeChangeJobPositionRequestDTO dto) {
        Employee current = findById(id);

        if (!current.isActive()) {
            throw new ConstraintException("Somente um registro ativo pode ter o cargo alterado.");
        }

        if (dto.effectiveDate().isBefore(current.getAdmissionDate())) {
            throw new ConstraintException("A data de vigência não pode ser anterior à data de admissão do registro atual.");
        }

        LocalDate terminationDate = dto.terminationDate() != null ? dto.terminationDate() : dto.effectiveDate();
        if (terminationDate.isBefore(current.getAdmissionDate())) {
            throw new ConstraintException("A data de desligamento do registro atual não pode ser anterior à data de admissão.");
        }
        if (terminationDate.isAfter(dto.effectiveDate())) {
            throw new ConstraintException("A data de desligamento do registro atual não pode ser posterior à data de vigência do novo cargo.");
        }

        Department newDepartment = departmentRepository.findById(dto.newDepartmentId())
                .orElseThrow(() -> new ObjectNotFoundException("Departamento com ID " + dto.newDepartmentId() + " não encontrado."));
        JobPosition newJobPosition = jobPositionRepository.findById(dto.newJobPositionId())
                .orElseThrow(() -> new ObjectNotFoundException("Cargo com ID " + dto.newJobPositionId() + " não encontrado."));

        if (current.getJobPosition().getId().equals(newJobPosition.getId())
                && current.getDepartment().getId().equals(newDepartment.getId())) {
            throw new ConstraintException("O novo registro deve ter alteração de cargo ou departamento.");
        }

        current.setActive(false);
        current.setTerminationDate(terminationDate);
        employeeRepository.save(current);

        Employee newRecord = new Employee();
        newRecord.setUser(current.getUser());
        newRecord.setAdmissionDate(dto.effectiveDate());
        newRecord.setTerminationDate(null);
        newRecord.setActive(true);
        newRecord.setDepartment(newDepartment);
        newRecord.setJobPosition(newJobPosition);

        return employeeRepository.save(newRecord);
    }

    @Transactional
    public void delete(UUID id) {
        Employee employee = findById(id);

        if (scheduleEntryRepository.existsByEmployeeId(id)
                || employeeTrainingRepository.existsByEmployeeId(id)
                || occupationalRecordRepository.existsByEmployeeId(id)) {
            throw new ConstraintException("Não é possível excluir um funcionário com vínculos de escala, treinamento ou registros ocupacionais.");
        }

        employeeRepository.delete(employee);
    }
}
