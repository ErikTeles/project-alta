package br.com.alta.api.domain.training;

import br.com.alta.api.domain.occupationalrecords.RecordType;
import br.com.alta.api.domain.occupationalrecords.RecordTypeRepository;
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
public class TrainingService {

    private final TrainingRepository trainingRepository;
    private final TrainingSessionRepository trainingSessionRepository;
    private final RecordTypeRepository recordTypeRepository;
    private final TrainingMapper trainingMapper;

    @Transactional(readOnly = true)
    public List<Training> findAll(Boolean active) {
        if (active == null) {
            return trainingRepository.findAll();
        }
        return trainingRepository.findAllByActive(active);
    }

    @Transactional(readOnly = true)
    public Training findById(UUID id) {
        return trainingRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Treinamento com ID " + id + " não encontrado."));
    }

    @Transactional
    public Training create(TrainingRequestDTO dto) {
        if (trainingRepository.existsByNameIgnoreCase(dto.name())) {
            throw new ConstraintException("Já existe um treinamento com esse nome.");
        }

        RecordType recordType = findRecordTypeById(dto.recordTypeId());
        Training training = trainingMapper.toEntity(dto);
        training.setRecordType(recordType);

        return trainingRepository.save(training);
    }

    @Transactional
    public Training update(UUID id, TrainingRequestDTO dto) {
        Training training = findById(id);

        if (trainingRepository.existsByNameIgnoreCaseAndIdNot(dto.name(), id)) {
            throw new ConstraintException("Já existe um treinamento com esse nome.");
        }

        RecordType recordType = findRecordTypeById(dto.recordTypeId());
        trainingMapper.updateEntity(dto, training);
        training.setRecordType(recordType);

        return trainingRepository.save(training);
    }

    @Transactional
    public void delete(UUID id) {
        Training training = findById(id);

        if (trainingSessionRepository.existsByTrainingId(id)) {
            throw new ConstraintException("O treinamento está vinculado a sessões e não pode ser excluído.");
        }

        try {
            trainingRepository.delete(training);
            trainingRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new DataIntegrityException("Não foi possível excluir o treinamento porque ele foi vinculado a uma sessão durante uma operação concorrente.", e);
        }
    }

    private RecordType findRecordTypeById(UUID id) {
        return recordTypeRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Tipo de registro com ID " + id + " não encontrado."));
    }
}
