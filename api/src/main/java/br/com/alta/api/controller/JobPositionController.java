package br.com.alta.api.controller;

import br.com.alta.api.domain.jobPosition.CreateJobPositionDTO;
import br.com.alta.api.domain.jobPosition.JobPosition;
import br.com.alta.api.domain.jobPosition.JobPositionMapper;
import br.com.alta.api.domain.jobPosition.JobPositionResponseDTO;
import br.com.alta.api.domain.jobPosition.JobPositionService;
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
@RequestMapping("/job-positions")
@RequiredArgsConstructor
@Tag(name = "Cargos", description = "Operações de gerenciamento de cargos")
public class JobPositionController {
    private final JobPositionService jobPositionService;
    private final JobPositionMapper jobPositionMapper;

    @GetMapping
    @Operation(
            summary = "Listar cargos",
            description = "Retorna todos os cargos cadastrados."
    )
    public ResponseEntity<List<JobPositionResponseDTO>> findAll() {
        return ResponseEntity.ok(jobPositionService.findAll().stream().map(jobPositionMapper::toResponseDTO).toList());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar cargo por ID",
            description = "Retorna os dados do cargo pelo identificador."
    )
    public ResponseEntity<JobPositionResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(jobPositionMapper.toResponseDTO(jobPositionService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Criar cargo",
            description = "Cadastra um novo cargo e retorna o recurso criado. Apenas administradores."
    )
    public ResponseEntity<JobPositionResponseDTO> create(@RequestBody @Valid CreateJobPositionDTO dto) {
        JobPosition jobPositionCreated = jobPositionService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(jobPositionCreated.getId()).toUri();

        return ResponseEntity.created(location).body(jobPositionMapper.toResponseDTO(jobPositionCreated));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Atualizar cargo",
            description = "Atualiza o nome e a descrição do cargo e retorna o recurso atualizado. Apenas administradores."
    )
    public ResponseEntity<JobPositionResponseDTO> update(@PathVariable UUID id,
                                                         @RequestBody @Valid CreateJobPositionDTO dto) {
        return ResponseEntity.ok(jobPositionMapper.toResponseDTO(jobPositionService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Excluir cargo",
            description = "Exclui o cargo e os vínculos dele com requisitos. Apenas administradores."
    )
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        jobPositionService.delete(id);

        return ResponseEntity.noContent().build();
    }
}