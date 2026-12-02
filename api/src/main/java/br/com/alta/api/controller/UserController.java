package br.com.alta.api.controller;

import br.com.alta.api.domain.user.CreateUserDTO;
import br.com.alta.api.domain.user.UserResponseDTO;
import br.com.alta.api.domain.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Operações de gerenciamento de usuários")
public class UserController {
    private final UserService userService;

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar usuário por ID",
            description = "Retorna os dados do usuário pelo identificador."
    )
    public ResponseEntity<UserResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping("/me")
    @Operation(
            summary = "Buscar usuário autenticado",
            description = "Retorna os dados do usuário autenticado pelo token."
    )
    public ResponseEntity<UserResponseDTO> findAuthenticatedUser() {
        return ResponseEntity.ok(userService.findAuthenticatedUser());
    }

    @PostMapping
    @Operation(
            summary = "Criar usuário",
            description = "Cadastra um novo usuário e retorna o recurso criado."
    )
    public ResponseEntity<UserResponseDTO> createUser(@RequestBody @Valid CreateUserDTO dto) {
        UserResponseDTO userCreated = userService.createUser(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(userCreated.id()).toUri();

        return ResponseEntity.created(location).body(userCreated);
    }
}
