package br.com.alta.api.domain.training;

import br.com.alta.api.domain.instructor.Instructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class TrainingSessionMapper {

    public TrainingSessionSummaryDTO toSummaryDTO(TrainingSession session) {
        return toSummaryDTO(session, List.of());
    }

    public TrainingSessionSummaryDTO toSummaryDTO(TrainingSession session, List<EmployeeTraining> participants) {
        List<TrainingSessionSummaryDTO.InstructorRef> instructors = session.getInstructors().stream()
                .sorted(Comparator.comparing(Instructor::getName, String.CASE_INSENSITIVE_ORDER))
                .map(instructor -> new TrainingSessionSummaryDTO.InstructorRef(instructor.getId(), instructor.getName()))
                .toList();

        List<TrainingSessionSummaryDTO.ParticipantRef> participantRefs = participants.stream()
                .sorted(Comparator.comparing(
                        participant -> participant.getEmployee().getUser().getName(),
                        String.CASE_INSENSITIVE_ORDER))
                .map(participant -> new TrainingSessionSummaryDTO.ParticipantRef(
                        participant.getEmployee().getId(),
                        participant.getEmployee().getUser().getName(),
                        participant.getEmployee().getDepartment().getName(),
                        participant.getStatus(),
                        participant.getCompletionDate(),
                        participant.getEmployee().isActive()))
                .toList();

        return new TrainingSessionSummaryDTO(
                session.getId(),
                session.getDate(),
                session.getStartTime(),
                session.getEndTime(),
                session.getWorkload(),
                session.getLocation(),
                session.getCapacity(),
                session.getStatus(),
                new TrainingSessionSummaryDTO.TrainingRef(session.getTraining().getId(), session.getTraining().getName()),
                instructors,
                participantRefs
        );
    }
}
