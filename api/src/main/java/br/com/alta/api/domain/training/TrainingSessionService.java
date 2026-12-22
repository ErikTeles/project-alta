package br.com.alta.api.domain.training;

import br.com.alta.api.domain.instructor.Instructor;
import br.com.alta.api.domain.instructor.InstructorRepository;
import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TrainingSessionService {

    private final TrainingSessionRepository trainingSessionRepository;
    private final TrainingRepository trainingRepository;
    private final InstructorRepository instructorRepository;
    private final TrainingSessionMapper trainingSessionMapper;

    @Transactional(readOnly = true)
    public List<TrainingSessionSummaryDTO> findByPeriod(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new ConstraintException("As datas inicial e final são obrigatórias.");
        }
        if (end.isBefore(start)) {
            throw new ConstraintException("A data final não pode ser anterior à data inicial.");
        }

        return trainingSessionRepository.findAllByPeriod(start, end).stream()
                .map(trainingSessionMapper::toSummaryDTO)
                .toList();
    }

    @Transactional
    public TrainingSessionSummaryDTO create(TrainingSessionCreateRequestDTO dto) {
        if (dto.endTime() != null && dto.startTime() != null && !dto.endTime().isAfter(dto.startTime())) {
            throw new ConstraintException("O horário de término deve ser posterior ao horário de início.");
        }

        Training training = trainingRepository.findById(dto.trainingId())
                .orElseThrow(() -> new ObjectNotFoundException("Treinamento com ID " + dto.trainingId() + " não encontrado."));

        Set<Instructor> instructors = resolveInstructors(dto.instructorIds());

        TrainingSession session = new TrainingSession(
                null,
                dto.date(),
                dto.startTime(),
                dto.endTime(),
                dto.location(),
                dto.capacity(),
                dto.status() != null ? dto.status() : TrainingStatus.SCHEDULED,
                training,
                instructors
        );

        return trainingSessionMapper.toSummaryDTO(trainingSessionRepository.save(session));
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
