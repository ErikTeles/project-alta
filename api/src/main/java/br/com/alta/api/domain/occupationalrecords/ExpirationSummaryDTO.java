package br.com.alta.api.domain.occupationalrecords;

public record ExpirationSummaryDTO(
        long expired,
        long noRecord,
        long due30,
        long due60,
        long ok
) {
}
