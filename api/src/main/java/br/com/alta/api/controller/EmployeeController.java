package br.com.alta.api.controller;

import br.com.alta.api.domain.employee.*;
import br.com.alta.api.domain.requirement.PendingRequirementDTO;
import br.com.alta.api.domain.requirement.PendingRequirementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@Tag(name = "Funcionários", description = "Operações de gerenciamento de funcionários")
@PreAuthorize("hasAnyRole('ADMIN','HR')")
public class EmployeeController {
    private final EmployeeService employeeService;
    private final EmployeeMapper employeeMapper;
    private final PendingRequirementService pendingRequirementService;

    @GetMapping
    @Operation(summary = "Listar funcionários", description = "Retorna uma página de funcionários com filtros de busca, setor e situação.")
    public ResponseEntity<Page<EmployeeSummaryDTO>> findAll(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID jobPositionId,
            @RequestParam(defaultValue = "true") boolean active,
            @RequestParam(required = false) EmployeeSituation situation,
            @ParameterObject @PageableDefault(size = 20, sort = "name") Pageable pageable
    ) {
        return ResponseEntity.ok(employeeService.findPage(
                q, departmentId, userId, jobPositionId, active, situation, pageable
        ));
    }

    @GetMapping("/summary")
    @Operation(summary = "Resumo de funcionários", description = "Retorna contagens gerais para o cabeçalho da listagem.")
    public ResponseEntity<EmployeeListSummaryDTO> summary() {
        return ResponseEntity.ok(employeeService.summary());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar funcionário por ID", description = "Retorna um registro de funcionário pelo identificador.")
    public ResponseEntity<EmployeeResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(employeeMapper.toResponseDTO(employeeService.findById(id)));
    }

    @GetMapping("/{id}/pending-requirements")
    @Operation(
            summary = "Listar pendências de treinamento",
            description = "Retorna os requisitos TRAINING do cargo sem registro ocupacional válido em nenhum treinamento vinculado."
    )
    public ResponseEntity<List<PendingRequirementDTO>> pendingRequirements(@PathVariable UUID id) {
        return ResponseEntity.ok(pendingRequirementService.findPendingForEmployee(id));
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
