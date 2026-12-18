package br.com.alta.api.domain.auth;

import br.com.alta.api.domain.user.Role;

import java.util.UUID;

public record UserSessionDTO(UUID id, String name, String email, Role role) {

}
