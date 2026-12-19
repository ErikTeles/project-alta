package br.com.alta.api.domain.occupationalrecords;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RecordType {

    EXAM("Exame"),
    TRAINING("Treinamento"),
    ASO("Atestado de Saúde Ocupacional");

    private final String description;
}
