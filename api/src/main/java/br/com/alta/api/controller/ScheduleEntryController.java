package br.com.alta.api.controller;

import br.com.alta.api.domain.schelude.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/schedule-entries")
@RequiredArgsConstructor
@Tag(name = "Escala", description = "Operações de gerenciamento de lançamentos de escala")
public class ScheduleEntryController {

    private final ScheduleEntryService scheduleEntryService;
    private final ScheduleEntryMapper scheduleEntryMapper;

    @GetMapping
    @Operation(summary = "Listar lançamentos de escala", description = "Retorna os lançamentos de escala. Pode filtrar por semana (weekStart) e/ou funcionário.")
    public ResponseEntity<List<ScheduleEntryResponseDTO>> findAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart,
            @RequestParam(required = false) UUID employeeId
    ) {
        return ResponseEntity.ok(
                scheduleEntryService.findAll(weekStart, employeeId).stream()
                        .map(scheduleEntryMapper::toResponseDTO)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar lançamento de escala por ID", description = "Retorna os dados do lançamento de escala pelo identificador.")
    public ResponseEntity<ScheduleEntryResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(scheduleEntryMapper.toResponseDTO(scheduleEntryService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Criar lançamento de escala", description = "Cadastra um novo lançamento de escala como rascunho. Apenas administradores e RH.")
    public ResponseEntity<ScheduleEntryResponseDTO> create(@RequestBody @Valid ScheduleEntryRequestDTO dto) {
        ScheduleEntry created = scheduleEntryService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();

        return ResponseEntity.created(location).body(scheduleEntryMapper.toResponseDTO(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Atualizar lançamento de escala", description = "Atualiza o tipo/turno de um lançamento de escala e registra auditoria quando houver alteração. Apenas administradores e RH.")
    public ResponseEntity<ScheduleEntryResponseDTO> update(@PathVariable UUID id, @RequestBody @Valid ScheduleEntryUpdateDTO dto) {
        return ResponseEntity.ok(scheduleEntryMapper.toResponseDTO(scheduleEntryService.update(id, dto)));
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Publicar lançamento de escala", description = "Publica um lançamento de escala em rascunho. Apenas administradores e RH.")
    public ResponseEntity<ScheduleEntryResponseDTO> publish(@PathVariable UUID id) {
        return ResponseEntity.ok(scheduleEntryMapper.toResponseDTO(scheduleEntryService.publish(id)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Excluir lançamento de escala", description = "Exclui um lançamento de escala em rascunho. Lançamentos publicados não podem ser excluídos. Apenas administradores.")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        scheduleEntryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
