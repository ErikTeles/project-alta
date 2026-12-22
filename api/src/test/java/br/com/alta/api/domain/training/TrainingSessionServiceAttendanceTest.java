package br.com.alta.api.domain.training;

import br.com.alta.api.domain.department.Department;
import br.com.alta.api.domain.employee.Employee;
import br.com.alta.api.domain.employee.EmployeeRepository;
import br.com.alta.api.domain.instructor.InstructorRepository;
import br.com.alta.api.domain.user.Role;
import br.com.alta.api.domain.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingSessionServiceAttendanceTest {

    @Mock
    private TrainingSessionRepository trainingSessionRepository;
    @Mock
    private TrainingRepository trainingRepository;
    @Mock
    private InstructorRepository instructorRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private EmployeeTrainingRepository employeeTrainingRepository;

    private TrainingSessionService trainingSessionService;

    @BeforeEach
    void setUp() {
        trainingSessionService = new TrainingSessionService(
                trainingSessionRepository,
                trainingRepository,
                instructorRepository,
                employeeRepository,
                employeeTrainingRepository,
                new TrainingSessionMapper()
        );
    }

    @Test
    void shouldMarkParticipantAsPresentAndCalculateExpiration() {
        TrainingSession session = session(TrainingStatus.SCHEDULED);
        Employee employee = employee("Maria Silva");
        EmployeeTraining participant = participant(session, employee, EmployeeTrainingStatus.SCHEDULED);

        when(trainingSessionRepository.findById(session.getId())).thenReturn(Optional.of(session));
        when(employeeTrainingRepository.findAllByTrainingSessionId(session.getId()))
                .thenReturn(List.of(participant));

        TrainingSessionSummaryDTO result = trainingSessionService.updateAttendance(
                session.getId(), employee.getId(), true);

        assertThat(participant.getStatus()).isEqualTo(EmployeeTrainingStatus.COMPLETED);
        assertThat(participant.getCompletionDate()).isNotNull();
        assertThat(participant.getExpirationDate()).isEqualTo(LocalDate.of(2027, 1, 10));
        assertThat(result.participants()).hasSize(1);
        assertThat(result.participants().getFirst().departmentName()).isEqualTo("Manutenção");
        verify(employeeTrainingRepository).save(participant);
    }

    @Test
    void shouldMarkParticipantAsAbsentAndClearDates() {
        TrainingSession session = session(TrainingStatus.SCHEDULED);
        Employee employee = employee("Maria Silva");
        EmployeeTraining participant = participant(session, employee, EmployeeTrainingStatus.COMPLETED);
        participant.setCompletionDate(LocalDateTime.now());
        participant.setExpirationDate(LocalDate.of(2027, 1, 10));

        when(trainingSessionRepository.findById(session.getId())).thenReturn(Optional.of(session));
        when(employeeTrainingRepository.findAllByTrainingSessionId(session.getId()))
                .thenReturn(List.of(participant));

        trainingSessionService.updateAttendance(session.getId(), employee.getId(), false);

        assertThat(participant.getStatus()).isEqualTo(EmployeeTrainingStatus.FAILED);
        assertThat(participant.getCompletionDate()).isNull();
        assertThat(participant.getExpirationDate()).isNull();
        verify(employeeTrainingRepository).save(participant);
    }

    @Test
    void shouldCloseSessionAndConvertPendingParticipantsToAbsent() {
        TrainingSession session = session(TrainingStatus.SCHEDULED);

        Employee presentEmployee = employee("Maria Silva");
        Employee pendingEmployee = employee("João Souza");
        EmployeeTraining present = participant(
                session, presentEmployee, EmployeeTrainingStatus.COMPLETED);
        EmployeeTraining pending = participant(
                session, pendingEmployee, EmployeeTrainingStatus.SCHEDULED);

        List<EmployeeTraining> participants = new ArrayList<>(List.of(present, pending));

        when(trainingSessionRepository.findById(session.getId())).thenReturn(Optional.of(session));
        when(employeeTrainingRepository.findAllByTrainingSessionId(session.getId()))
                .thenReturn(participants);

        TrainingSessionSummaryDTO result = trainingSessionService.close(session.getId());

        assertThat(session.getStatus()).isEqualTo(TrainingStatus.EXECUTED);
        assertThat(present.getStatus()).isEqualTo(EmployeeTrainingStatus.COMPLETED);
        assertThat(present.getCompletionDate()).isNotNull();
        assertThat(present.getExpirationDate()).isEqualTo(LocalDate.of(2027, 1, 10));
        assertThat(pending.getStatus()).isEqualTo(EmployeeTrainingStatus.FAILED);
        assertThat(pending.getCompletionDate()).isNull();
        assertThat(pending.getExpirationDate()).isNull();
        assertThat(result.status()).isEqualTo(TrainingStatus.EXECUTED);
        verify(employeeTrainingRepository).saveAll(anyList());
        verify(trainingSessionRepository).save(session);
    }

    private TrainingSession session(TrainingStatus status) {
        Training training = new Training();
        training.setId(UUID.randomUUID());
        training.setName("NR-35");
        training.setWorkload(8);
        training.setValidityPeriod(12);
        training.setActive(true);

        TrainingSession session = new TrainingSession();
        session.setId(UUID.randomUUID());
        session.setDate(LocalDate.of(2026, 1, 10));
        session.setStartTime(LocalTime.of(8, 0));
        session.setEndTime(LocalTime.of(12, 0));
        session.setLocation("Sala 1");
        session.setCapacity(10);
        session.setStatus(status);
        session.setTraining(training);
        session.setInstructors(new HashSet<>());
        return session;
    }

    private Employee employee(String name) {
        Department department = new Department();
        department.setId(UUID.randomUUID());
        department.setName("Manutenção");
        department.setActive(true);

        User user = new User(
                UUID.randomUUID(),
                name,
                "colaborador@alta.com",
                "12345678",
                "12345678901",
                null,
                null,
                Role.EMPLOYEE);

        Employee employee = new Employee();
        employee.setId(UUID.randomUUID());
        employee.setUser(user);
        employee.setDepartment(department);
        employee.setActive(true);
        return employee;
    }

    private EmployeeTraining participant(
            TrainingSession session,
            Employee employee,
            EmployeeTrainingStatus status
    ) {
        EmployeeTraining participant = new EmployeeTraining();
        participant.setId(UUID.randomUUID());
        participant.setEmployee(employee);
        participant.setTrainingSession(session);
        participant.setStatus(status);
        participant.setEnrollmentDate(LocalDateTime.now());
        return participant;
    }
}
