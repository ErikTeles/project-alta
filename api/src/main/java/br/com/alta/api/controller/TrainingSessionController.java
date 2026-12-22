package br.com.alta.api.controller;

import br.com.alta.api.domain.training.TrainingSessionCreateRequestDTO;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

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
}
