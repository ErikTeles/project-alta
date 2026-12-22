package br.com.alta.api.domain.schelude;

import br.com.alta.api.domain.employee.Employee;
import br.com.alta.api.domain.employee.EmployeeRepository;
import br.com.alta.api.domain.shift.Shift;
import br.com.alta.api.domain.shift.ShiftRepository;
import br.com.alta.api.domain.user.UserService;
import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.DataIntegrityException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScheduleEntryService {

    private final ScheduleEntryRepository scheduleEntryRepository;
    private final ScheduleEntryChangeRepository scheduleEntryChangeRepository;
    private final EmployeeRepository employeeRepository;
    private final ShiftRepository shiftRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public List<ScheduleEntry> findAll(LocalDate weekStart, UUID employeeId) {
        if (weekStart != null && employeeId != null) {
            return scheduleEntryRepository.findAllByWeekStartAndEmployeeId(weekStart, employeeId);
        }
        if (weekStart != null) {
            return scheduleEntryRepository.findAllByWeekStart(weekStart);
        }
        if (employeeId != null) {
            return scheduleEntryRepository.findAllByEmployeeId(employeeId);
        }
        return scheduleEntryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ScheduleEntry findById(UUID id) {
        return scheduleEntryRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Lançamento de escala com ID " + id + " não encontrado."));
    }

    @Transactional
    public ScheduleEntry create(ScheduleEntryRequestDTO dto) {
        Employee employee = employeeRepository.findById(dto.employeeId())
                .orElseThrow(() -> new ObjectNotFoundException("Funcionário com ID " + dto.employeeId() + " não encontrado."));

        if (!employee.isActive()) {
            throw new ConstraintException("Não é possível criar lançamento para um funcionário inativo.");
        }

        Shift shift = resolveShift(dto.entryType(), dto.shiftId());

        if (scheduleEntryRepository.existsByEmployeeIdAndWorkDate(dto.employeeId(), dto.workDate())) {
            throw new ConstraintException("Já existe um lançamento de escala para este funcionário nesta data.");
        }

        ScheduleEntry entry = new ScheduleEntry();
        entry.setEmployee(employee);
        entry.setWorkDate(dto.workDate());
        entry.setEntryType(dto.entryType());
        entry.setShift(shift);
        entry.setStatus(ScheduleStatus.DRAFT);
        entry.setCreatedBy(userService.getAuthenticatedUser());

        try {
            return scheduleEntryRepository.save(entry);
        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException("Não foi possível criar o lançamento de escala devido a um conflito de dados.", e);
        }
    }

    @Transactional
    public ScheduleEntry update(UUID id, ScheduleEntryUpdateDTO dto) {
        ScheduleEntry entry = findById(id);
        Shift newShift = resolveShift(dto.entryType(), dto.shiftId());

        boolean entryTypeChanged = entry.getEntryType() != dto.entryType();
        boolean shiftChanged = !sameShift(entry.getShift(), newShift);

        if (entryTypeChanged || shiftChanged) {
            ScheduleEntryChange change = new ScheduleEntryChange(
                    null,
                    entry,
                    entry.getShift(),
                    entry.getEntryType(),
                    userService.getAuthenticatedUser(),
                    dto.reason(),
                    LocalDateTime.now()
            );
            scheduleEntryChangeRepository.save(change);
        }

        entry.setEntryType(dto.entryType());
        entry.setShift(newShift);

        try {
            return scheduleEntryRepository.save(entry);
        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException("Não foi possível atualizar o lançamento de escala devido a um conflito de dados.", e);
        }
    }

    @Transactional
    public ScheduleEntry publish(UUID id) {
        ScheduleEntry entry = findById(id);
        if (entry.getStatus() == ScheduleStatus.PUBLISHED) {
            return entry;
        }
        entry.setStatus(ScheduleStatus.PUBLISHED);
        return scheduleEntryRepository.save(entry);
    }

    @Transactional
    public void delete(UUID id) {
        ScheduleEntry entry = findById(id);
        if (entry.getStatus() == ScheduleStatus.PUBLISHED) {
            throw new ConstraintException("Não é possível excluir um lançamento de escala publicado.");
        }
        scheduleEntryRepository.delete(entry);
    }

    private Shift resolveShift(ScheduleEntryType entryType, UUID shiftId) {
        if (entryType == ScheduleEntryType.WORK) {
            if (shiftId == null) {
                throw new ConstraintException("O turno é obrigatório para lançamentos do tipo WORK.");
            }
            Shift shift = shiftRepository.findById(shiftId)
                    .orElseThrow(() -> new ObjectNotFoundException("Turno com ID " + shiftId + " não encontrado."));
            if (!shift.isActive()) {
                throw new ConstraintException("Não é possível alocar um turno inativo.");
            }
            return shift;
        }

        if (shiftId != null) {
            throw new ConstraintException("O turno deve ser vazio para lançamentos que não são do tipo WORK.");
        }
        return null;
    }

    private boolean sameShift(Shift current, Shift next) {
        if (current == null && next == null) {
            return true;
        }
        if (current == null || next == null) {
            return false;
        }
        return current.getId().equals(next.getId());
    }
}
