package br.com.alta.api.controller;

import br.com.alta.api.domain.occupationalrecords.ExpirationResponseDTO;
import br.com.alta.api.domain.occupationalrecords.ExpirationStatus;
import br.com.alta.api.domain.occupationalrecords.OccupationalExpirationService;
import br.com.alta.api.domain.occupationalrecords.OccupationalRecordRequestDTO;
import br.com.alta.api.domain.occupationalrecords.OccupationalRecordResponseDTO;
import br.com.alta.api.domain.occupationalrecords.OccupationalRecordService;
import br.com.alta.api.domain.occupationalrecords.RecordType;
import br.com.alta.api.domain.occupationalrecords.TrainingCertificateRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/occupational-records")
@RequiredArgsConstructor
@Tag(name = "Registros ocupacionais", description = "Operações de registros ocupacionais e certificados")
public class OccupationalRecordController {

    private final OccupationalRecordService occupationalRecordService;
    private final OccupationalExpirationService occupationalExpirationService;

    @GetMapping("/expirations")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(
            summary = "Listar vencimentos por requisito",
            description = "Retorna indicadores, itens paginados e aderência por requisito para treinamentos, exames ou ASOs. Apenas administradores e RH."
    )
    public ResponseEntity<ExpirationResponseDTO> findExpirations(
            @RequestParam(defaultValue = "TRAINING") RecordType type,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) ExpirationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(occupationalExpirationService.findExpirations(
                type, q, status, page, size));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(
            summary = "Cadastrar registro de exame ou ASO",
            description = "Cria um registro ocupacional do tipo EXAM ou ASO vinculado a um requisito do mesmo tipo, com PDF opcional. Apenas administradores e RH."
    )
    public ResponseEntity<OccupationalRecordResponseDTO> createHealthRecord(
            @Valid @ModelAttribute OccupationalRecordRequestDTO dto,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        OccupationalRecordResponseDTO created = occupationalRecordService.createHealthRecord(dto, file);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PostMapping(value = "/training-certificates", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(
            summary = "Cadastrar certificado externo de treinamento",
            description = "Cria um registro ocupacional do tipo TRAINING com o PDF do certificado. Apenas administradores e RH."
    )
    public ResponseEntity<OccupationalRecordResponseDTO> createTrainingCertificate(
            @Valid @ModelAttribute TrainingCertificateRequestDTO dto,
            @RequestPart("file") MultipartFile file
    ) {
        OccupationalRecordResponseDTO created = occupationalRecordService.createTrainingCertificate(dto, file);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }
}
