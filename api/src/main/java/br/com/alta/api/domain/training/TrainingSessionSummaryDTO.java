package br.com.alta.api.domain.training;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record TrainingSessionSummaryDTO(
        UUID id,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        String location,
        Integer capacity,
        TrainingStatus status,
        TrainingRef training,
        List<InstructorRef> instructors
) {
    public record TrainingRef(UUID id, String name) {
    }

    public record InstructorRef(UUID id, String name) {
    }
}
