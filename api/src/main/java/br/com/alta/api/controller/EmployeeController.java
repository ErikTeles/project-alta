package br.com.alta.api.controller;

import br.com.alta.api.domain.employee.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@Tag(name = "Funcionários", description = "Operações de gerenciamento de funcionários")
@PreAuthorize("hasAnyRole('ADMIN','HR')")
public class EmployeeController {
    private final EmployeeService employeeService;
    private final EmployeeMapper employeeMapper;

    @GetMapping
    @Operation(summary = "Listar funcionários", description = "Retorna a página de funcionários com filtros de busca, setor e situação.")
    public ResponseEntity<EmployeeListResponseDTO> findAll(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID jobPositionId,
            @RequestParam(defaultValue = "true") boolean active,
            @RequestParam(required = false) EmployeeSituation situation,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort
    ) {
        return ResponseEntity.ok(employeeService.findPage(
                q, departmentId, userId, jobPositionId, active, situation, page, size, sort
        ));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar funcionário por ID", description = "Retorna um registro de funcionário pelo identificador.")
    public ResponseEntity<EmployeeResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(employeeMapper.toResponseDTO(employeeService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Criar funcionário", description = "Cria um usuário (perfil EMPLOYEE) e o registro de funcionário vinculado.")
    public ResponseEntity<EmployeeResponseDTO> create(@RequestBody @Valid EmployeeCreateRequestDTO dto) {
        Employee created = employeeService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(employeeMapper.toResponseDTO(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar funcionário", description = "Atualiza os dados de um registro de funcionário.")
    public ResponseEntity<EmployeeResponseDTO> update(@PathVariable UUID id, @RequestBody @Valid EmployeeUpdateRequestDTO dto) {
        return ResponseEntity.ok(employeeMapper.toResponseDTO(employeeService.update(id, dto)));
    }

    @PostMapping("/{id}/change-job-position")
    @Operation(summary = "Alterar cargo do funcionário", description = "Encerra o registro atual e cria um novo registro com o novo cargo/departamento.")
    public ResponseEntity<EmployeeResponseDTO> changeJobPosition(
            @PathVariable UUID id,
            @RequestBody @Valid EmployeeChangeJobPositionRequestDTO dto
    ) {
        Employee created = employeeService.changeJobPosition(id, dto);

        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/employees/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(employeeMapper.toResponseDTO(created));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir funcionário", description = "Exclui um registro de funcionário sem vínculos dependentes.")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
