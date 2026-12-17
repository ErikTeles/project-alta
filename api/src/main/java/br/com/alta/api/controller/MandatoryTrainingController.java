package br.com.alta.api.controller;

import br.com.alta.api.domain.trainingmatrix.MandatoryTraining;
import br.com.alta.api.domain.trainingmatrix.MandatoryTrainingMapper;
import br.com.alta.api.domain.trainingmatrix.MandatoryTrainingRequestDTO;
import br.com.alta.api.domain.trainingmatrix.MandatoryTrainingResponseDTO;
import br.com.alta.api.domain.trainingmatrix.MandatoryTrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/mandatory-trainings")
@RequiredArgsConstructor
@Tag(name = "Treinamentos obrigatórios", description = "Regras de obrigatoriedade, validade e reciclagem definidas pelo RH")
public class MandatoryTrainingController {

    private final MandatoryTrainingService mandatoryTrainingService;
    private final MandatoryTrainingMapper mandatoryTrainingMapper;

    @GetMapping
    @Operation(summary = "Listar obrigatoriedades", description = "Retorna todas as regras cadastradas, ativas e inativas.")
    public ResponseEntity<List<MandatoryTrainingResponseDTO>> findAll() {
        return ResponseEntity.ok(mandatoryTrainingService.findAll().stream()
                .map(mandatoryTrainingMapper::toResponseDTO)
                .toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar obrigatoriedade por ID")
    public ResponseEntity<MandatoryTrainingResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(mandatoryTrainingMapper.toResponseDTO(mandatoryTrainingService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Criar obrigatoriedade", description = "Cadastra uma regra de treinamento obrigatório. Apenas administradores.")
    public ResponseEntity<MandatoryTrainingResponseDTO> create(
            @RequestBody @Valid MandatoryTrainingRequestDTO dto) {
        MandatoryTraining created = mandatoryTrainingService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();

        return ResponseEntity.created(location).body(mandatoryTrainingMapper.toResponseDTO(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Atualizar obrigatoriedade", description = "Atualiza a regra. O histórico de treinamentos não é alterado.")
    public ResponseEntity<MandatoryTrainingResponseDTO> update(
            @PathVariable UUID id,
            @RequestBody @Valid MandatoryTrainingRequestDTO dto) {
        return ResponseEntity.ok(
                mandatoryTrainingMapper.toResponseDTO(mandatoryTrainingService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Excluir obrigatoriedade", description = "Remove a regra. Registros históricos de treinamento são preservados.")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        mandatoryTrainingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
