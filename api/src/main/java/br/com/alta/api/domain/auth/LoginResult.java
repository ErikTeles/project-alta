package br.com.alta.api.domain.auth;

import br.com.alta.api.domain.user.User;

public record LoginResult(String token, User user) {
}
