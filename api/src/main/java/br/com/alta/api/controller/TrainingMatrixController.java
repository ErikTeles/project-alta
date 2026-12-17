package br.com.alta.api.controller;

import br.com.alta.api.domain.trainingmatrix.TrainingMatrixAlertDTO;
import br.com.alta.api.domain.trainingmatrix.TrainingMatrixDashboardDTO;
import br.com.alta.api.domain.trainingmatrix.TrainingMatrixEntryDTO;
import br.com.alta.api.domain.trainingmatrix.TrainingMatrixFilter;
import br.com.alta.api.domain.trainingmatrix.TrainingMatrixService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/training-matrix")
@RequiredArgsConstructor
@Tag(name = "Matriz de treinamentos", description = "Situação dos treinamentos obrigatórios por colaborador, indicadores e alertas")
public class TrainingMatrixController {

    private final TrainingMatrixService trainingMatrixService;

    @GetMapping
    @Operation(
            summary = "Consultar matriz",
            description = "Relaciona colaboradores ativos às obrigatoriedades aplicáveis com última realização, vencimento, reciclagem e situação."
    )
    public ResponseEntity<List<TrainingMatrixEntryDTO>> findMatrix(
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID jobPositionId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expirationFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expirationTo) {

        return ResponseEntity.ok(trainingMatrixService.findMatrix(
                filter(unit, area, departmentId, jobPositionId, expirationFrom, expirationTo)));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Indicadores da matriz", description = "Totais de obrigatoriedades, pendências, vencidos, a vencer e percentual de conformidade.")
    public ResponseEntity<TrainingMatrixDashboardDTO> dashboard(
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID jobPositionId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expirationFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expirationTo) {

        return ResponseEntity.ok(trainingMatrixService.dashboard(
                filter(unit, area, departmentId, jobPositionId, expirationFrom, expirationTo)));
    }

    @GetMapping("/alerts")
    @Operation(summary = "Alertas da matriz", description = "Avisos de treinamentos vencidos, próximos do vencimento e pendentes.")
    public ResponseEntity<List<TrainingMatrixAlertDTO>> alerts(
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID jobPositionId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expirationFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expirationTo) {

        return ResponseEntity.ok(trainingMatrixService.findAlerts(
                filter(unit, area, departmentId, jobPositionId, expirationFrom, expirationTo)));
    }

    private TrainingMatrixFilter filter(
            String unit,
            String area,
            UUID departmentId,
            UUID jobPositionId,
            LocalDate expirationFrom,
            LocalDate expirationTo
    ) {
        return new TrainingMatrixFilter(unit, area, departmentId, jobPositionId, expirationFrom, expirationTo);
    }
}
