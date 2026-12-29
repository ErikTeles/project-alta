package br.com.alta.api.domain.occupationalrecords;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ExpirationStatus {
    EXPIRED(0, "Vencido"),
    NO_RECORD(1, "Sem registro"),
    DUE_30(2, "Vence em 30 dias"),
    DUE_60(3, "Vence em 60 dias"),
    OK(4, "Em dia");

    private final int priority;
    private final String description;
}
