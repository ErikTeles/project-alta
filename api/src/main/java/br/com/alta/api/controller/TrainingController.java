package br.com.alta.api.controller;

import br.com.alta.api.domain.training.TrainingRepository;
import br.com.alta.api.domain.training.TrainingSummaryDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/trainings")
@RequiredArgsConstructor
@Tag(name = "Treinamentos", description = "Consulta dos treinamentos disponíveis para obrigatoriedade")
public class TrainingController {

    private final TrainingRepository trainingRepository;

    @GetMapping
    @Operation(
            summary = "Listar treinamentos",
            description = "Retorna os treinamentos cadastrados com o tipo de registro e a validade."
    )
    public ResponseEntity<List<TrainingSummaryDTO>> findAll() {
        List<TrainingSummaryDTO> trainings = trainingRepository.findAllWithRecordType().stream()
                .map(training -> new TrainingSummaryDTO(
                        training.getId(),
                        training.getName(),
                        training.getDescription(),
                        training.getWorkload(),
                        training.getValidityPeriod(),
                        Boolean.TRUE.equals(training.getActive()),
                        training.getRecordType().getId(),
                        training.getRecordType().getName()))
                .toList();

        return ResponseEntity.ok(trainings);
    }
}
