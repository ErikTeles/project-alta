package br.com.alta.api.domain.employee;

import br.com.alta.api.domain.department.Department;
import br.com.alta.api.domain.department.DepartmentRepository;
import br.com.alta.api.domain.jobPosition.JobPosition;
import br.com.alta.api.domain.jobPosition.JobPositionRepository;
import br.com.alta.api.domain.occupationalrecords.OccupationalRecordRepository;
import br.com.alta.api.domain.schelude.ScheduleEntryRepository;
import br.com.alta.api.domain.training.EmployeeTraining;
import br.com.alta.api.domain.training.EmployeeTrainingRepository;
import br.com.alta.api.domain.training.EmployeeTrainingStatus;
import br.com.alta.api.domain.user.User;
import br.com.alta.api.domain.user.UserService;
import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private static final int WARN_WINDOW_DAYS = 30;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> ALLOWED_SORTS = Set.of("name", "nextDue", "department");

    private final EmployeeRepository employeeRepository;
    private final UserService userService;
    private final EmployeeMapper employeeMapper;
    private final DepartmentRepository departmentRepository;
    private final JobPositionRepository jobPositionRepository;
    private final ScheduleEntryRepository scheduleEntryRepository;
    private final EmployeeTrainingRepository employeeTrainingRepository;
    private final OccupationalRecordRepository occupationalRecordRepository;

    /**
     * Listagem paginada da tela de colaboradores.
     *
     * <p>A paginação é feita em memória de propósito: a situação depende de um agregado por pessoa
     * (treinamentos de todos os registros de vínculo do usuário, ver {@link #latestTrainings}), e o
     * filtro por situação precisa acontecer depois do cálculo. Com o volume atual (centenas de
     * colaboradores) são duas consultas por requisição; se o volume crescer, o caminho é levar a
     * agregação para o banco com uma subquery de MIN(expiration_date) sem mudar o contrato.</p>
     */
    @Transactional(readOnly = true)
    public Page<EmployeeSummaryDTO> findPage(
            String q,
            UUID departmentId,
            UUID userId,
            UUID jobPositionId,
            Boolean active,
            EmployeeSituation situation,
            Pageable pageable
    ) {
        Pageable safePageable = sanitizePageable(pageable);

        List<Employee> employees = employeeRepository.search(
                active,
                departmentId,
                userId,
                jobPositionId,
                namePattern(q),
                cpfPattern(q),
                Pageable.unpaged()
        ).getContent();

        Map<UUID, List<EmployeeTraining>> trainingsByUser = trainingsByUser(employees);
        LocalDate today = LocalDate.now();

        List<EmployeeSummaryDTO> summaries = employees.stream()
                .map(employee -> toSummary(employee, trainingsByUser.getOrDefault(employee.getUser().getId(), List.of()), today))
                .filter(summary -> situation == null || summary.situation() == situation)
                .sorted(comparator(sortKey(safePageable)))
                .toList();

        int totalElements = summaries.size();
        int page = safePageable.getPageNumber();
        int size = safePageable.getPageSize();
        int fromIndex = Math.min(page * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<EmployeeSummaryDTO> content = new ArrayList<>(summaries.subList(fromIndex, toIndex));
        return new PageImpl<>(content, safePageable, totalElements);
    }

    @Transactional(readOnly = true)
    public EmployeeListSummaryDTO summary() {
        return new EmployeeListSummaryDTO(
                employeeRepository.countByActiveTrue(),
                employeeRepository.countDistinctDepartmentsByActiveTrue()
        );
    }

    @Transactional(readOnly = true)
    public Employee findById(UUID id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Funcionário com ID " + id + " não encontrado."));
    }

    @Transactional
    public Employee create(EmployeeCreateRequestDTO dto) {
        User user = userService.create(employeeMapper.toCreateUserDTO(dto.user()));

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

    private Pageable sanitizePageable(Pageable pageable) {
        Sort safeSort = Sort.unsorted();
        for (Sort.Order order : pageable.getSort()) {
            if (ALLOWED_SORTS.contains(order.getProperty())) {
                safeSort = safeSort.and(Sort.by(order.getDirection(), order.getProperty()));
            }
        }

        if (safeSort.isUnsorted()) {
            safeSort = Sort.by(Sort.Direction.ASC, "name");
        }

        int size = pageable.getPageSize() <= 0 ? DEFAULT_PAGE_SIZE : Math.min(pageable.getPageSize(), MAX_PAGE_SIZE);
        int page = Math.max(pageable.getPageNumber(), 0);
        return PageRequest.of(page, size, safeSort);
    }

    private String sortKey(Pageable pageable) {
        Sort.Order order = pageable.getSort().stream().findFirst().orElse(null);
        if (order == null) {
            return "name";
        }
        return order.getProperty();
    }

    private Map<UUID, List<EmployeeTraining>> trainingsByUser(List<Employee> employees) {
        Set<UUID> userIds = employees.stream()
                .map(employee -> employee.getUser().getId())
                .collect(Collectors.toSet());

        if (userIds.isEmpty()) {
            return Map.of();
        }

        return employeeTrainingRepository.findAllByUserIds(userIds).stream()
                .collect(Collectors.groupingBy(training -> training.getEmployee().getUser().getId()));
    }

    private EmployeeSummaryDTO toSummary(Employee employee, List<EmployeeTraining> trainings, LocalDate today) {
        List<EmployeeTrainingSummaryDTO> trainingSummaries = latestTrainings(trainings);
        LocalDate nextDueDate = trainingSummaries.isEmpty() ? null : trainingSummaries.getFirst().expirationDate();
        String nextDueTrainingName = trainingSummaries.isEmpty() ? null : trainingSummaries.getFirst().name();

        return new EmployeeSummaryDTO(
                employee.getId(),
                employee.getUser().getId(),
                employee.getUser().getName(),
                maskCpf(employee.getUser().getCpf()),
                new EmployeeSummaryDTO.DepartmentRef(employee.getDepartment().getId(), employee.getDepartment().getName()),
                new EmployeeSummaryDTO.JobPositionRef(employee.getJobPosition().getId(), employee.getJobPosition().getName()),
                trainingSummaries,
                nextDueDate,
                nextDueTrainingName,
                situation(nextDueDate, today)
        );
    }

    /**
     * Mantém apenas treinamentos concluídos com validade, deduplicados por treinamento
     * (o colaborador pode ter o mesmo treinamento em registros de vínculo diferentes),
     * preservando a maior data de expiração. Ordena pelo vencimento mais próximo.
     */
    private List<EmployeeTrainingSummaryDTO> latestTrainings(List<EmployeeTraining> trainings) {
        Map<UUID, EmployeeTraining> latest = new LinkedHashMap<>();

        for (EmployeeTraining training : trainings) {
            if (training.getStatus() != EmployeeTrainingStatus.COMPLETED || training.getExpirationDate() == null) {
                continue;
            }

            UUID trainingId = training.getTrainingSession().getTraining().getId();
            EmployeeTraining current = latest.get(trainingId);

            if (current == null || training.getExpirationDate().isAfter(current.getExpirationDate())) {
                latest.put(trainingId, training);
            }
        }

        return latest.values().stream()
                .sorted(Comparator.comparing(EmployeeTraining::getExpirationDate))
                .map(training -> new EmployeeTrainingSummaryDTO(
                        training.getTrainingSession().getTraining().getId(),
                        training.getTrainingSession().getTraining().getName(),
                        training.getExpirationDate(),
                        training.getStatus()))
                .toList();
    }

    private EmployeeSituation situation(LocalDate nextDueDate, LocalDate today) {
        if (nextDueDate == null) {
            return EmployeeSituation.NONE;
        }
        if (nextDueDate.isBefore(today)) {
            return EmployeeSituation.DANGER;
        }
        if (!nextDueDate.isAfter(today.plusDays(WARN_WINDOW_DAYS))) {
            return EmployeeSituation.WARN;
        }
        return EmployeeSituation.OK;
    }

    private String maskCpf(String cpf) {
        if (cpf == null || cpf.length() != 11) {
            return cpf;
        }
        return "***." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-**";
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

    private Comparator<EmployeeSummaryDTO> comparator(String sort) {
        Comparator<EmployeeSummaryDTO> byName = Comparator.comparing(
                summary -> summary.name() == null ? "" : summary.name().toLowerCase(Locale.ROOT));

        if ("nextDue".equalsIgnoreCase(sort)) {
            return Comparator.comparing(
                            EmployeeSummaryDTO::nextDueDate,
                            Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(byName);
        }

        if ("department".equalsIgnoreCase(sort)) {
            return Comparator.comparing(
                            (EmployeeSummaryDTO summary) -> summary.department().name().toLowerCase(Locale.ROOT))
                    .thenComparing(byName);
        }

        return byName;
    }
}
