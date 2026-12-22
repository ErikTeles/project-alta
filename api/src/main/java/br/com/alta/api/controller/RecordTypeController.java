package br.com.alta.api.controller;

import br.com.alta.api.domain.occupationalrecords.RecordType;
import br.com.alta.api.domain.occupationalrecords.RecordTypeRepository;
import br.com.alta.api.domain.occupationalrecords.RecordTypeResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/record-types")
@RequiredArgsConstructor
@Tag(name = "Tipos de Registro", description = "Operações de consulta de tipos de registro ocupacional")
public class RecordTypeController {

    private final RecordTypeRepository recordTypeRepository;

    @GetMapping
    @Operation(summary = "Listar tipos de registro", description = "Retorna os tipos de registro disponíveis para cadastro de treinamentos.")
    public ResponseEntity<List<RecordTypeResponseDTO>> findAll() {
        List<RecordTypeResponseDTO> response = recordTypeRepository.findAllByOrderByNameAsc().stream()
                .map(recordType -> new RecordTypeResponseDTO(recordType.getId(), recordType.getName()))
                .toList();

        return ResponseEntity.ok(response);
    }
}
