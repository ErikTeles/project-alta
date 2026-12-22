package br.com.alta.api.controller;

import br.com.alta.api.domain.instructor.Instructor;
import br.com.alta.api.domain.instructor.InstructorCreateRequestDTO;
import br.com.alta.api.domain.instructor.InstructorMapper;
import br.com.alta.api.domain.instructor.InstructorResponseDTO;
import br.com.alta.api.domain.instructor.InstructorService;
import br.com.alta.api.domain.instructor.InstructorSummaryDTO;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/instructors")
@RequiredArgsConstructor
@Tag(name = "Instrutores", description = "Operações de gerenciamento de instrutores")
@PreAuthorize("hasAnyRole('ADMIN','HR')")
public class InstructorController {
    private final InstructorService instructorService;
    private final InstructorMapper instructorMapper;

    @GetMapping
    @Operation(summary = "Listar instrutores", description = "Retorna uma página de instrutores com filtro de busca por nome ou CPF.")
    public ResponseEntity<Page<InstructorSummaryDTO>> findAll(
            @RequestParam(required = false) String q,
            @ParameterObject @PageableDefault(size = 20, sort = "name") Pageable pageable
    ) {
        return ResponseEntity.ok(instructorService.findPage(q, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar instrutor por ID", description = "Retorna um instrutor pelo identificador.")
    public ResponseEntity<InstructorResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(instructorMapper.toResponseDTO(instructorService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Criar instrutor", description = "Cadastra um novo instrutor.")
    public ResponseEntity<InstructorResponseDTO> create(@RequestBody @Valid InstructorCreateRequestDTO dto) {
        Instructor created = instructorService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(instructorMapper.toResponseDTO(created));
    }
}
