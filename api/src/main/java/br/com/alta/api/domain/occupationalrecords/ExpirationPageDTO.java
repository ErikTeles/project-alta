package br.com.alta.api.domain.occupationalrecords;

public record ExpirationPageDTO(
        int size,
        long totalElements,
        int totalPages,
        int number
) {
}
