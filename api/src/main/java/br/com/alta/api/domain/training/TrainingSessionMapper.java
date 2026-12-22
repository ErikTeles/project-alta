package br.com.alta.api.domain.training;

import br.com.alta.api.domain.instructor.Instructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class TrainingSessionMapper {

    public TrainingSessionSummaryDTO toSummaryDTO(TrainingSession session) {
        List<TrainingSessionSummaryDTO.InstructorRef> instructors = session.getInstructors().stream()
                .sorted(Comparator.comparing(Instructor::getName, String.CASE_INSENSITIVE_ORDER))
                .map(instructor -> new TrainingSessionSummaryDTO.InstructorRef(instructor.getId(), instructor.getName()))
                .toList();

        return new TrainingSessionSummaryDTO(
                session.getId(),
                session.getDate(),
                session.getStartTime(),
                session.getEndTime(),
                session.getLocation(),
                session.getCapacity(),
                session.getStatus(),
                new TrainingSessionSummaryDTO.TrainingRef(session.getTraining().getId(), session.getTraining().getName()),
                instructors
        );
    }
}
