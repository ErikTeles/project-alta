package br.com.alta.api.domain.occupationalrecords;

import br.com.alta.api.domain.employee.Employee;
import br.com.alta.api.domain.employee.EmployeeRepository;
import br.com.alta.api.domain.requirement.Requirement;
import br.com.alta.api.domain.requirement.RequirementRepository;
import br.com.alta.api.domain.training.Training;
import br.com.alta.api.domain.training.TrainingRepository;
import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import br.com.alta.api.infra.storage.FileStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OccupationalRecordService {

    private static final int MAX_FILENAME_LENGTH = 255;
    private static final byte[] PDF_HEADER = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    private final OccupationalRecordRepository occupationalRecordRepository;
    private final FileRepository fileRepository;
    private final EmployeeRepository employeeRepository;
    private final TrainingRepository trainingRepository;
    private final RequirementRepository requirementRepository;
    private final FileStorage fileStorage;
    private final OccupationalRecordMapper occupationalRecordMapper;

    @Value("${app.occupational-records.max-file-size-bytes:10485760}")
    private long maxFileSizeBytes;

    @Transactional
    public OccupationalRecordResponseDTO createTrainingCertificate(
            TrainingCertificateRequestDTO dto,
            MultipartFile file
    ) {
        validatePdf(file);

        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Funcionário com ID " + dto.getEmployeeId() + " não encontrado."));
        Training training = trainingRepository.findById(dto.getTrainingId())
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Treinamento com ID " + dto.getTrainingId() + " não encontrado."));

        LocalDate expirationDate = resolveExpirationDate(
                dto.getPerformedAt(), dto.getExpirationDate(), training);

        String storageKey = UUID.randomUUID().toString();
        storeFile(storageKey, file);
        registerRollbackCleanup(storageKey);

        OccupationalRecord record = occupationalRecordRepository.save(new OccupationalRecord(
                null,
                training.getName(),
                dto.getPerformedAt(),
                expirationDate,
                employee,
                RecordType.TRAINING,
                training,
                null,
                null
        ));

        File storedFile = fileRepository.save(new File(
                null,
                safeFilename(file.getOriginalFilename(), "certificado.pdf"),
                storageKey,
                MediaType.APPLICATION_PDF_VALUE,
                record
        ));

        return occupationalRecordMapper.toResponseDTO(record, storedFile);
    }

    @Transactional
    public OccupationalRecordResponseDTO createHealthRecord(
            OccupationalRecordRequestDTO dto,
            MultipartFile file
    ) {
        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Funcionário com ID " + dto.getEmployeeId() + " não encontrado."));
        Requirement requirement = requirementRepository.findById(dto.getRequirementId())
                .orElseThrow(() -> new ObjectNotFoundException(
                        "Requisito com ID " + dto.getRequirementId() + " não encontrado."));

        RecordType recordType = requirement.getType();
        if (recordType != RecordType.EXAM && recordType != RecordType.ASO) {
            throw new ConstraintException(
                    "Este cadastro aceita apenas requisitos do tipo EXAM ou ASO. "
                            + "Para treinamentos, use o cadastro de certificado externo.");
        }

        LocalDate expirationDate = validateExplicitExpiration(
                dto.getPerformedAt(), dto.getExpirationDate());
        boolean hasFile = file != null && !file.isEmpty();
        String storageKey = null;

        if (hasFile) {
            validatePdf(file);
            storageKey = UUID.randomUUID().toString();
            storeFile(storageKey, file);
            registerRollbackCleanup(storageKey);
        }

        OccupationalRecord record = occupationalRecordRepository.save(new OccupationalRecord(
                null,
                requirement.getName(),
                dto.getPerformedAt(),
                expirationDate,
                employee,
                recordType,
                null,
                null,
                requirement
        ));

        File storedFile = null;
        if (hasFile) {
            storedFile = fileRepository.save(new File(
                    null,
                    safeFilename(file.getOriginalFilename(), "documento.pdf"),
                    storageKey,
                    MediaType.APPLICATION_PDF_VALUE,
                    record
            ));
        }

        return occupationalRecordMapper.toResponseDTO(record, storedFile);
    }

    private void validatePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ConstraintException("O arquivo PDF é obrigatório.");
        }
        if (file.getSize() > maxFileSizeBytes) {
            throw new ConstraintException("O arquivo PDF excede o tamanho máximo permitido.");
        }

        String contentType = file.getContentType();
        if (contentType == null
                || !contentType.toLowerCase(Locale.ROOT).startsWith(MediaType.APPLICATION_PDF_VALUE)) {
            throw new ConstraintException("O arquivo enviado deve ser um PDF.");
        }

        try (InputStream content = file.getInputStream()) {
            byte[] header = content.readNBytes(PDF_HEADER.length);
            if (!startsWith(header, PDF_HEADER)) {
                throw new ConstraintException("O arquivo enviado não é um PDF válido.");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler o arquivo enviado.", e);
        }
    }

    private boolean startsWith(byte[] content, byte[] prefix) {
        if (content.length < prefix.length) {
            return false;
        }
        for (int index = 0; index < prefix.length; index++) {
            if (content[index] != prefix[index]) {
                return false;
            }
        }
        return true;
    }

    private LocalDate validateExplicitExpiration(LocalDate performedAt, LocalDate expirationDate) {
        if (expirationDate != null && expirationDate.isBefore(performedAt)) {
            throw new ConstraintException("A validade não pode ser anterior à data de realização.");
        }
        return expirationDate;
    }

    private LocalDate resolveExpirationDate(LocalDate performedAt, LocalDate expirationDate, Training training) {
        if (expirationDate != null) {
            if (expirationDate.isBefore(performedAt)) {
                throw new ConstraintException("A validade não pode ser anterior à data de realização.");
            }
            return expirationDate;
        }

        Integer validityPeriod = training.getValidityPeriod();
        if (validityPeriod == null || validityPeriod <= 0) {
            return null;
        }
        return performedAt.plusMonths(validityPeriod);
    }

    private void storeFile(String storageKey, MultipartFile file) {
        try (InputStream content = file.getInputStream()) {
            fileStorage.store(storageKey, content, file.getSize(), file.getContentType());
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler o arquivo enviado.", e);
        }
    }

    private void registerRollbackCleanup(String storageKey) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != TransactionSynchronization.STATUS_COMMITTED) {
                    deleteQuietly(storageKey);
                }
            }
        });
    }

    private void deleteQuietly(String storageKey) {
        try {
            fileStorage.delete(storageKey);
        } catch (RuntimeException ignored) {
            // Um arquivo órfão pode ser removido posteriormente por rotina de limpeza.
        }
    }

    private String safeFilename(String filename, String defaultFilename) {
        if (filename == null || filename.isBlank()) {
            return defaultFilename;
        }

        String normalized = filename.replace('\\', '/');
        int lastSeparator = normalized.lastIndexOf('/');
        if (lastSeparator >= 0) {
            normalized = normalized.substring(lastSeparator + 1);
        }

        normalized = normalized.trim();
        if (normalized.isBlank()) {
            return defaultFilename;
        }
        if (normalized.length() > MAX_FILENAME_LENGTH) {
            return normalized.substring(0, MAX_FILENAME_LENGTH);
        }
        return normalized;
    }
}
