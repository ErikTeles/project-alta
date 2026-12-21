package br.com.alta.api.domain.shift;

import br.com.alta.api.domain.schelude.ScheduleEntryChangeRepository;
import br.com.alta.api.domain.schelude.ScheduleEntryRepository;
import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.DataIntegrityException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final ScheduleEntryRepository scheduleEntryRepository;
    private final ScheduleEntryChangeRepository scheduleEntryChangeRepository;
    private final ShiftMapper shiftMapper;

    @Transactional(readOnly = true)
    public List<Shift> findAll(Boolean active) {
        if (active == null) {
            return shiftRepository.findAll();
        }
        return shiftRepository.findAllByActive(active);
    }

    @Transactional(readOnly = true)
    public Shift findById(UUID id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Turno com ID " + id + " não encontrado."));
    }

    @Transactional
    public Shift create(ShiftRequestDTO dto) {
        if (shiftRepository.existsByNameIgnoreCase(dto.name())) {
            throw new ConstraintException("Já existe um turno com esse nome.");
        }

        Shift shift = shiftMapper.toEntity(dto);
        return shiftRepository.save(shift);
    }

    @Transactional
    public Shift update(UUID id, ShiftRequestDTO dto) {
        Shift shift = findById(id);

        if (shiftRepository.existsByNameIgnoreCaseAndIdNot(dto.name(), id)) {
            throw new ConstraintException("Já existe um turno com esse nome.");
        }

        shiftMapper.updateEntity(dto, shift);
        return shift;
    }

    @Transactional
    public void delete(UUID id) {
        Shift shift = findById(id);

        if (scheduleEntryRepository.existsByShiftId(id) || scheduleEntryChangeRepository.existsByOldShiftId(id)) {
            throw new ConstraintException("O turno está vinculado a lançamentos de escala e não pode ser excluído.");
        }

        try {
            shiftRepository.delete(shift);
            shiftRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException("Não foi possível excluir o turno porque ele foi vinculado a uma escala durante uma operação concorrente.", e);
        }
    }
}
