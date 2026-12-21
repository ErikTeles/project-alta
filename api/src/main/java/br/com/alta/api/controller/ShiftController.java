package br.com.alta.api.controller;

import br.com.alta.api.domain.shift.*;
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
@RequestMapping("/shifts")
@RequiredArgsConstructor
@Tag(name = "Turnos", description = "Operações de gerenciamento de turnos")
public class ShiftController {

    private final ShiftService shiftService;
    private final ShiftMapper shiftMapper;

    @GetMapping
    @Operation(summary = "Listar turnos", description = "Retorna os turnos cadastrados. Pode filtrar por status ativo.")
    public ResponseEntity<List<ShiftResponseDTO>> findAll(@RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(shiftService.findAll(active).stream().map(shiftMapper::toResponseDTO).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar turno por ID", description = "Retorna os dados do turno pelo identificador.")
    public ResponseEntity<ShiftResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(shiftMapper.toResponseDTO(shiftService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Criar turno", description = "Cadastra um novo turno e retorna o recurso criado. Apenas administradores.")
    public ResponseEntity<ShiftResponseDTO> create(@RequestBody @Valid ShiftRequestDTO dto) {
        Shift created = shiftService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();

        return ResponseEntity.created(location).body(shiftMapper.toResponseDTO(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Atualizar turno", description = "Atualiza os dados do turno pelo identificador. Apenas administradores.")
    public ResponseEntity<ShiftResponseDTO> update(@PathVariable UUID id, @RequestBody @Valid ShiftRequestDTO dto) {
        return ResponseEntity.ok(shiftMapper.toResponseDTO(shiftService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Excluir turno", description = "Exclui um turno que não esteja vinculado a lançamentos de escala. Apenas administradores.")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        shiftService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
