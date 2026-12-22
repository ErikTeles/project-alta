package br.com.alta.api.controller;

import br.com.alta.api.domain.training.ParticipantAttendanceRequestDTO;
import br.com.alta.api.domain.training.TrainingSessionCreateRequestDTO;
import br.com.alta.api.domain.training.TrainingSessionParticipantsRequestDTO;
import br.com.alta.api.domain.training.TrainingSessionService;
import br.com.alta.api.domain.training.TrainingSessionSummaryDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/training-sessions")
@RequiredArgsConstructor
@Tag(name = "Sessões de Treinamento", description = "Operações de gerenciamento de sessões de treinamento (agenda)")
public class TrainingSessionController {

    private final TrainingSessionService trainingSessionService;

    @GetMapping
    @Operation(summary = "Listar sessões por período", description = "Retorna as sessões de treinamento no intervalo de datas informado (usado pela agenda).")
    public ResponseEntity<List<TrainingSessionSummaryDTO>> findByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        return ResponseEntity.ok(trainingSessionService.findByPeriod(start, end));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar sessão por ID", description = "Retorna os dados de uma sessão de treinamento, incluindo instrutores e colaboradores.")
    public ResponseEntity<TrainingSessionSummaryDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(trainingSessionService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Criar sessão de treinamento", description = "Cadastra uma nova sessão de treinamento (turma).")
    public ResponseEntity<TrainingSessionSummaryDTO> create(@RequestBody @Valid TrainingSessionCreateRequestDTO dto) {
        TrainingSessionSummaryDTO created = trainingSessionService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}/participants/{employeeId}/attendance")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Registrar presença", description = "Marca um participante da turma como presente ou ausente.")
    public ResponseEntity<TrainingSessionSummaryDTO> updateAttendance(
            @PathVariable UUID id,
            @PathVariable UUID employeeId,
            @RequestBody @Valid ParticipantAttendanceRequestDTO dto
    ) {
        return ResponseEntity.ok(trainingSessionService.updateAttendance(
                id, employeeId, Boolean.TRUE.equals(dto.present())));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Encerrar turma", description = "Encerra a turma, consolida as presenças e atualiza as validades dos presentes.")
    public ResponseEntity<TrainingSessionSummaryDTO> close(@PathVariable UUID id) {
        return ResponseEntity.ok(trainingSessionService.close(id));
    }

    @PutMapping("/{id}/employees")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Atualizar colaboradores da turma", description = "Define a lista de colaboradores vinculados à sessão de treinamento.")
    public ResponseEntity<TrainingSessionSummaryDTO> updateParticipants(
            @PathVariable UUID id,
            @RequestBody @Valid TrainingSessionParticipantsRequestDTO dto
    ) {
        return ResponseEntity.ok(trainingSessionService.updateParticipants(id, dto));
    }
}
