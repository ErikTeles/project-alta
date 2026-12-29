package br.com.alta.api.domain.training;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record TrainingSessionSummaryDTO(
        UUID id,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        Integer workload,
        String location,
        Integer capacity,
        TrainingStatus status,
        TrainingRef training,
        List<InstructorRef> instructors,
        List<ParticipantRef> participants
) {
    public record TrainingRef(UUID id, String name) {
    }

    public record InstructorRef(UUID id, String name) {
    }

    public record ParticipantRef(
            UUID employeeId,
            String name,
            String departmentName,
            EmployeeTrainingStatus status,
            LocalDateTime attendanceAt,
            boolean active
    ) {
    }
}
