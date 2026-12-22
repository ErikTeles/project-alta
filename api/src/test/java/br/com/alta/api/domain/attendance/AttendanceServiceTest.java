package br.com.alta.api.domain.attendance;

import br.com.alta.api.domain.department.Department;
import br.com.alta.api.domain.employee.Employee;
import br.com.alta.api.domain.training.EmployeeTraining;
import br.com.alta.api.domain.training.EmployeeTrainingRepository;
import br.com.alta.api.domain.training.EmployeeTrainingStatus;
import br.com.alta.api.domain.training.TrainingStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private EmployeeTrainingRepository employeeTrainingRepository;

    private AttendanceService attendanceService;

    @BeforeEach
    void setUp() {
        attendanceService = new AttendanceService(employeeTrainingRepository);
    }

    @Test
    void shouldCalculateRateAndDepartmentBreakdown() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 1, 30);
        LocalDate previousFrom = LocalDate.of(2025, 12, 2);
        LocalDate previousTo = LocalDate.of(2025, 12, 31);

        UUID maintenanceId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(employeeTrainingRepository.findAllForAttendancePeriod(from, to, TrainingStatus.EXECUTED))
                .thenReturn(List.of(
                        link("Manutenção", maintenanceId, EmployeeTrainingStatus.COMPLETED),
                        link("Manutenção", maintenanceId, EmployeeTrainingStatus.FAILED),
                        link("Produção", productionId, EmployeeTrainingStatus.COMPLETED),
                        link("Produção", productionId, EmployeeTrainingStatus.SCHEDULED)
                ));
        when(employeeTrainingRepository.findAllForAttendancePeriod(
                previousFrom, previousTo, TrainingStatus.EXECUTED))
                .thenReturn(List.of(
                        link("Manutenção", maintenanceId, EmployeeTrainingStatus.COMPLETED)
                ));

        AttendanceSummaryDTO summary = attendanceService.summary(from, to);

        assertThat(summary.rate()).isEqualTo(67);
        assertThat(summary.present()).isEqualTo(2);
        assertThat(summary.absent()).isEqualTo(1);
        assertThat(summary.total()).isEqualTo(3);
        assertThat(summary.previousRate()).isEqualTo(100);
        assertThat(summary.byDepartment()).hasSize(2);
        assertThat(summary.byDepartment().getFirst().departmentName()).isEqualTo("Produção");
        assertThat(summary.byDepartment().getFirst().rate()).isEqualTo(100);
        assertThat(summary.byDepartment().get(1).departmentName()).isEqualTo("Manutenção");
        assertThat(summary.byDepartment().get(1).rate()).isEqualTo(50);
    }

    @Test
    void shouldReturnNullRateWhenThereAreNoEvaluatedParticipants() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 1, 30);

        when(employeeTrainingRepository.findAllForAttendancePeriod(from, to, TrainingStatus.EXECUTED))
                .thenReturn(List.of());
        when(employeeTrainingRepository.findAllForAttendancePeriod(
                LocalDate.of(2025, 12, 2), LocalDate.of(2025, 12, 31), TrainingStatus.EXECUTED))
                .thenReturn(List.of());

        AttendanceSummaryDTO summary = attendanceService.summary(from, to);

        assertThat(summary.rate()).isNull();
        assertThat(summary.previousRate()).isNull();
        assertThat(summary.present()).isZero();
        assertThat(summary.absent()).isZero();
        assertThat(summary.total()).isZero();
        assertThat(summary.byDepartment()).isEmpty();
    }

    private EmployeeTraining link(
            String departmentName,
            UUID departmentId,
            EmployeeTrainingStatus status
    ) {
        Department department = new Department();
        department.setId(departmentId);
        department.setName(departmentName);
        department.setActive(true);

        Employee employee = new Employee();
        employee.setId(UUID.randomUUID());
        employee.setDepartment(department);
        employee.setActive(true);

        EmployeeTraining link = new EmployeeTraining();
        link.setEmployee(employee);
        link.setStatus(status);
        return link;
    }
}
