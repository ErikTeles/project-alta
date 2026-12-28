package br.com.alta.api.domain.requirement;

import br.com.alta.api.domain.employee.Employee;
import br.com.alta.api.domain.employee.EmployeeRepository;
import br.com.alta.api.domain.jobPosition.JobPositionRequirement;
import br.com.alta.api.domain.occupationalrecords.OccupationalRecordRepository;
import br.com.alta.api.domain.occupationalrecords.RecordType;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PendingRequirementService {

    private final EmployeeRepository employeeRepository;
    private final OccupationalRecordRepository occupationalRecordRepository;

    @Transactional(readOnly = true)
    public List<PendingRequirementDTO> findPendingForEmployee(UUID employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ObjectNotFoundException("Funcionário com ID " + employeeId + " não encontrado."));

        Set<UUID> satisfiedRequirementIds = new HashSet<>(
                occupationalRecordRepository.findSatisfiedRequirementIds(
                        employee.getUser().getId(),
                        RecordType.TRAINING,
                        RecordType.TRAINING,
                        LocalDate.now()
                )
        );

        List<PendingRequirementDTO> pending = new ArrayList<>();
        for (JobPositionRequirement jobPositionRequirement : employee.getJobPosition().getRequirements()) {
            Requirement requirement = jobPositionRequirement.getRequirement();
            if (requirement.getType() != RecordType.TRAINING
                    || satisfiedRequirementIds.contains(requirement.getId())) {
                continue;
            }

            pending.add(new PendingRequirementDTO(
                    requirement.getId(),
                    requirement.getName(),
                    requirement.getDescription(),
                    Boolean.TRUE.equals(jobPositionRequirement.getIsMandatory())
            ));
        }

        pending.sort((first, second) -> {
            int mandatoryComparison = Boolean.compare(second.isMandatory(), first.isMandatory());
            if (mandatoryComparison != 0) {
                return mandatoryComparison;
            }
            String firstName = first.name() == null ? "" : first.name();
            String secondName = second.name() == null ? "" : second.name();
            return String.CASE_INSENSITIVE_ORDER.compare(firstName, secondName);
        });

        return pending;
    }
}
