package br.com.alta.api.controller;

import br.com.alta.api.domain.department.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/departments")
@RequiredArgsConstructor
@Tag(name = "Departamentos", description = "Operações de gerenciamento de departamentos")
public class DepartmentController {
    private final DepartmentService departmentService;
    private final DepartmentMapper departmentMapper;

    @GetMapping
    @Operation(summary = "Listar departamentos", description = "Retorna a lista de departamentos.")
    public ResponseEntity<List<DepartmentResponseDTO>> findAll() {
        return ResponseEntity.ok(departmentService.findAll().stream().map(departmentMapper::toResponseDTO).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar departamento por ID", description = "Retorna os dados do departamento pelo identificador.")
    public ResponseEntity<DepartmentResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(departmentMapper.toResponseDTO(departmentService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Criar departamento", description = "Cadastra um novo departamento e retorna o recurso criado.")
    public ResponseEntity<DepartmentResponseDTO> create(@RequestBody @Valid CreateDepartmentDTO dto) {
        Department created = departmentService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();

        return ResponseEntity.created(location).body(departmentMapper.toResponseDTO(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar departamento", description = "Atualiza os dados de um departamento pelo identificador.")
    public ResponseEntity<DepartmentResponseDTO> update(@PathVariable UUID id, @RequestBody @Valid CreateDepartmentDTO dto) {
        return ResponseEntity.ok(departmentMapper.toResponseDTO(departmentService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir departamento", description = "Exclui um departamento que não esteja associado a funcionários.")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        departmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
