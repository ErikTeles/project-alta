package br.com.alta.api.controller;

import br.com.alta.api.domain.jobPosition.CreateRequirementDTO;
import br.com.alta.api.domain.jobPosition.RequirementResponseDTO;
import br.com.alta.api.domain.jobPosition.RequirementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import br.com.alta.api.domain.jobPosition.UpdateRequirementDTO;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/requirements")
@RequiredArgsConstructor
@Tag(name = "Requisitos", description = "Operações de gerenciamento de requisitos das vagas")
public class RequirementController {
    private final RequirementService requirementService;

    @GetMapping
    @Operation(
            summary = "Listar requisitos",
            description = "Retorna todos os requisitos cadastrados."
    )
    public ResponseEntity<List<RequirementResponseDTO>> findAll() {
        return ResponseEntity.ok(requirementService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar requisito por ID",
            description = "Retorna os dados do requisito pelo identificador."
    )
    public ResponseEntity<RequirementResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(requirementService.findById(id));
    }

    @PostMapping
    @Operation(
            summary = "Criar requisito",
            description = "Cadastra um novo requisito e retorna o recurso criado."
    )
    public ResponseEntity<RequirementResponseDTO> create(@RequestBody @Valid CreateRequirementDTO dto) {
        RequirementResponseDTO requirementCreated = requirementService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(requirementCreated.id()).toUri();

        return ResponseEntity.created(location).body(requirementCreated);
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Atualizar requisito",
        description = "Atualiza o nome e a descrição do requisito pelo identificador."
    )
    public ResponseEntity<RequirementResponseDTO> update(
        @PathVariable UUID id,
        @RequestBody @Valid UpdateRequirementDTO dto
    ) {
    return ResponseEntity.ok(requirementService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Excluir requisito",
            description = "Remove o requisito pelo identificador."
    )
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        requirementService.delete(id);
        return ResponseEntity.noContent().build();
    }
}