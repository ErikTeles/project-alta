package br.com.alta.api.domain.training;

import br.com.alta.api.domain.employee.Employee;
import br.com.alta.api.domain.employee.EmployeeRepository;
import br.com.alta.api.domain.instructor.Instructor;
import br.com.alta.api.domain.instructor.InstructorRepository;
import br.com.alta.api.domain.occupationalrecords.OccupationalRecord;
import br.com.alta.api.domain.occupationalrecords.OccupationalRecordRepository;
import br.com.alta.api.domain.occupationalrecords.RecordType;
import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainingSessionService {

    private final TrainingSessionRepository trainingSessionRepository;
    private final TrainingRepository trainingRepository;
    private final InstructorRepository instructorRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeTrainingRepository employeeTrainingRepository;
    private final OccupationalRecordRepository occupationalRecordRepository;
    private final TrainingSessionMapper trainingSessionMapper;

    @Transactional(readOnly = true)
    public List<TrainingSessionSummaryDTO> findByPeriod(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new ConstraintException("As datas inicial e final são obrigatórias.");
        }
        if (end.isBefore(start)) {
            throw new ConstraintException("A data final não pode ser anterior à data inicial.");
        }

        List<TrainingSession> sessions = trainingSessionRepository.findAllByPeriod(start, end);
        Map<UUID, List<EmployeeTraining>> participantsBySession = participantsBySession(sessions);

        return sessions.stream()
                .map(session -> trainingSessionMapper.toSummaryDTO(
                        session,
                        participantsBySession.getOrDefault(session.getId(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public TrainingSessionSummaryDTO findById(UUID id) {
        TrainingSession session = trainingSessionRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Sessão de treinamento com ID " + id + " não encontrada."));

        return trainingSessionMapper.toSummaryDTO(session, employeeTrainingRepository.findAllByTrainingSessionId(id));
    }

    @Transactional
    public TrainingSessionSummaryDTO create(TrainingSessionCreateRequestDTO dto) {
        if (dto.endTime() != null && dto.startTime() != null && !dto.endTime().isAfter(dto.startTime())) {
            throw new ConstraintException("O horário de término deve ser posterior ao horário de início.");
        }

        Training training = trainingRepository.findById(dto.trainingId())
                .orElseThrow(() -> new ObjectNotFoundException("Treinamento com ID " + dto.trainingId() + " não encontrado."));

        Set<Instructor> instructors = resolveInstructors(dto.instructorIds());
        Set<UUID> employeeIds = normalizeIds(dto.employeeIds());
        List<Employee> employees = resolveActiveEmployees(employeeIds);
        validateCapacity(dto.capacity(), employeeIds.size());

        TrainingSession session = new TrainingSession(
                null,
                dto.date(),
                dto.startTime(),
                dto.endTime(),
                dto.workload(),
                dto.location(),
                dto.capacity(),
                dto.status() != null ? dto.status() : TrainingStatus.SCHEDULED,
                training,
                instructors
        );

        TrainingSession saved = trainingSessionRepository.save(session);
        List<EmployeeTraining> participants = enroll(saved, employees);

        return trainingSessionMapper.toSummaryDTO(saved, participants);
    }

    @Transactional
    public TrainingSessionSummaryDTO updateParticipants(UUID id, TrainingSessionParticipantsRequestDTO dto) {
        TrainingSession session = trainingSessionRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Sessão de treinamento com ID " + id + " não encontrada."));

        Set<UUID> requestedIds = normalizeIds(dto.employeeIds());
        List<EmployeeTraining> existing = employeeTrainingRepository.findAllByTrainingSessionId(id);
        Map<UUID, EmployeeTraining> existingByEmployeeId = existing.stream()
                .collect(Collectors.toMap(link -> link.getEmployee().getId(), Function.identity()));

        List<EmployeeTraining> toRemove = existing.stream()
                .filter(link -> !requestedIds.contains(link.getEmployee().getId()))
                .toList();

        boolean hasLockedLink = toRemove.stream().anyMatch(link ->
                link.getStatus() == EmployeeTrainingStatus.COMPLETED
                        || link.getStatus() == EmployeeTrainingStatus.FAILED);
        if (hasLockedLink) {
            throw new ConstraintException(
                    "Não é possível remover colaboradores com treinamento concluído ou falho.");
        }

        validateCapacity(session.getCapacity(), requestedIds.size());

        List<UUID> newEmployeeIds = requestedIds.stream()
                .filter(employeeId -> !existingByEmployeeId.containsKey(employeeId))
                .toList();
        List<Employee> newEmployees = resolveActiveEmployees(newEmployeeIds);

        employeeTrainingRepository.deleteAll(toRemove);
        List<EmployeeTraining> added = enroll(session, newEmployees);

        List<EmployeeTraining> finalParticipants = new ArrayList<>();
        for (EmployeeTraining link : existing) {
            if (requestedIds.contains(link.getEmployee().getId())) {
                finalParticipants.add(link);
            }
        }
        finalParticipants.addAll(added);

        return trainingSessionMapper.toSummaryDTO(session, finalParticipants);
    }

    @Transactional
    public TrainingSessionSummaryDTO updateAttendance(UUID id, UUID employeeId, boolean present) {
        TrainingSession session = findSession(id);
        ensureAttendanceEditable(session);

        List<EmployeeTraining> participants = employeeTrainingRepository.findAllByTrainingSessionId(id);
        EmployeeTraining link = participants.stream()
                .filter(participant -> participant.getEmployee().getId().equals(employeeId))
                .findFirst()
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Colaborador com ID " + employeeId + " não está vinculado a esta turma."));

        if (present) {
            markPresent(session, link);
        } else {
            link.setStatus(EmployeeTrainingStatus.FAILED);
            link.setCompletionDate(null);
            link.setExpirationDate(null);
        }

        employeeTrainingRepository.save(link);
        return trainingSessionMapper.toSummaryDTO(session, participants);
    }

    @Transactional
    public TrainingSessionSummaryDTO close(UUID id) {
        TrainingSession session = findSession(id);

        if (session.getStatus() == TrainingStatus.CANCELLED) {
            throw new ConstraintException("Não é possível encerrar uma turma cancelada.");
        }
        if (session.getStatus() == TrainingStatus.EXECUTED) {
            throw new ConstraintException("A turma já foi encerrada.");
        }

        List<EmployeeTraining> participants = employeeTrainingRepository.findAllByTrainingSessionId(id);
        LocalDateTime now = LocalDateTime.now();
        LocalDate performedAt = session.getDate() != null ? session.getDate() : LocalDate.now();
        List<OccupationalRecord> recordsToCreate = new ArrayList<>();

        for (EmployeeTraining participant : participants) {
            if (participant.getStatus() == EmployeeTrainingStatus.COMPLETED) {
                if (participant.getCompletionDate() == null) {
                    participant.setCompletionDate(now);
                }
                if (participant.getExpirationDate() == null) {
                    participant.setExpirationDate(expirationDateFor(session));
                }
                if (!occupationalRecordRepository.existsByEmployeeTrainingId(participant.getId())) {
                    recordsToCreate.add(new OccupationalRecord(
                            null,
                            session.getTraining().getName(),
                            performedAt,
                            participant.getExpirationDate(),
                            participant.getEmployee(),
                            RecordType.TRAINING,
                            session.getTraining(),
                            participant,
                            null
                    ));
                }
            } else if (participant.getStatus() == EmployeeTrainingStatus.SCHEDULED) {
                participant.setStatus(EmployeeTrainingStatus.FAILED);
                participant.setCompletionDate(null);
                participant.setExpirationDate(null);
            }
        }

        employeeTrainingRepository.saveAll(participants);
        if (!recordsToCreate.isEmpty()) {
            occupationalRecordRepository.saveAll(recordsToCreate);
        }
        session.setStatus(TrainingStatus.EXECUTED);
        trainingSessionRepository.save(session);

        return trainingSessionMapper.toSummaryDTO(session, participants);
    }

    private TrainingSession findSession(UUID id) {
        return trainingSessionRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Sessão de treinamento com ID " + id + " não encontrada."));
    }

    private void ensureAttendanceEditable(TrainingSession session) {
        if (session.getStatus() == TrainingStatus.EXECUTED) {
            throw new ConstraintException("Não é possível alterar a presença de uma turma encerrada.");
        }
        if (session.getStatus() == TrainingStatus.CANCELLED) {
            throw new ConstraintException("Não é possível alterar a presença de uma turma cancelada.");
        }
    }

    private void markPresent(TrainingSession session, EmployeeTraining participant) {
        participant.setStatus(EmployeeTrainingStatus.COMPLETED);
        if (participant.getCompletionDate() == null) {
            participant.setCompletionDate(LocalDateTime.now());
        }
        if (participant.getExpirationDate() == null) {
            participant.setExpirationDate(expirationDateFor(session));
        }
    }

    private LocalDate expirationDateFor(TrainingSession session) {
        Integer validityPeriod = session.getTraining().getValidityPeriod();
        if (validityPeriod == null || validityPeriod <= 0) {
            return null;
        }
        LocalDate baseDate = session.getDate() != null ? session.getDate() : LocalDate.now();
        return baseDate.plusMonths(validityPeriod);
    }

    private Map<UUID, List<EmployeeTraining>> participantsBySession(List<TrainingSession> sessions) {
        if (sessions.isEmpty()) {
            return Map.of();
        }

        List<UUID> sessionIds = sessions.stream().map(TrainingSession::getId).toList();
        return employeeTrainingRepository.findAllByTrainingSessionIdIn(sessionIds).stream()
                .collect(Collectors.groupingBy(link -> link.getTrainingSession().getId()));
    }

    private Set<UUID> normalizeIds(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return Set.of();
        }

        Set<UUID> uniqueIds = new LinkedHashSet<>();
        for (UUID id : ids) {
            if (id == null) {
                throw new ConstraintException("Os IDs de colaboradores não podem ser nulos.");
            }
            uniqueIds.add(id);
        }
        return uniqueIds;
    }

    private List<Employee> resolveActiveEmployees(Collection<UUID> employeeIds) {
        if (employeeIds.isEmpty()) {
            return List.of();
        }

        List<Employee> employees = employeeRepository.findAllByIdWithUser(employeeIds);
        if (employees.size() != employeeIds.size()) {
            throw new ObjectNotFoundException("Um ou mais colaboradores informados não foram encontrados.");
        }
        if (employees.stream().anyMatch(employee -> !employee.isActive())) {
            throw new ConstraintException("Apenas colaboradores ativos podem ser associados a treinamentos.");
        }

        return employees.stream()
                .sorted(Comparator.comparing(
                        employee -> employee.getUser().getName(),
                        String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private void validateCapacity(Integer capacity, int participantCount) {
        if (capacity != null && participantCount > capacity) {
            throw new ConstraintException(
                    "A quantidade de colaboradores (" + participantCount
                            + ") excede a capacidade da turma (" + capacity + ").");
        }
    }

    private List<EmployeeTraining> enroll(TrainingSession session, List<Employee> employees) {
        if (employees.isEmpty()) {
            return List.of();
        }

        LocalDateTime now = LocalDateTime.now();
        List<EmployeeTraining> links = employees.stream()
                .map(employee -> new EmployeeTraining(
                        null,
                        employee,
                        session,
                        EmployeeTrainingStatus.SCHEDULED,
                        now,
                        null,
                        null))
                .toList();

        return employeeTrainingRepository.saveAll(links);
    }

    private Set<Instructor> resolveInstructors(List<UUID> instructorIds) {
        if (instructorIds == null || instructorIds.isEmpty()) {
            return new HashSet<>();
        }

        List<Instructor> instructors = instructorRepository.findAllById(instructorIds);
        if (instructors.size() != new HashSet<>(instructorIds).size()) {
            throw new ObjectNotFoundException("Um ou mais instrutores informados não foram encontrados.");
        }

        return new HashSet<>(instructors);
    }
}
