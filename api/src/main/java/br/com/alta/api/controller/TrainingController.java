package br.com.alta.api.controller;

import br.com.alta.api.domain.training.Training;
import br.com.alta.api.domain.training.TrainingMapper;
import br.com.alta.api.domain.training.TrainingRequestDTO;
import br.com.alta.api.domain.training.TrainingResponseDTO;
import br.com.alta.api.domain.training.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/trainings")
@RequiredArgsConstructor
@Tag(name = "Trainings", description = "Training management operations")
public class TrainingController {

    private final TrainingService trainingService;
    private final TrainingMapper trainingMapper;

    @GetMapping
    @Operation(summary = "List trainings", description = "Returns registered trainings. Can filter by active status.")
    public ResponseEntity<List<TrainingResponseDTO>> findAll(@RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(trainingService.findAll(active).stream().map(trainingMapper::toResponseDTO).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get training by ID", description = "Returns training data by identifier.")
    public ResponseEntity<TrainingResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(trainingMapper.toResponseDTO(trainingService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Create training", description = "Creates a new training and returns the created resource. Admin and HR only.")
    public ResponseEntity<TrainingResponseDTO> create(@RequestBody @Valid TrainingRequestDTO dto) {
        Training created = trainingService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();

        return ResponseEntity.created(location).body(trainingMapper.toResponseDTO(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Update training", description = "Updates training data by identifier. Admin and HR only.")
    public ResponseEntity<TrainingResponseDTO> update(@PathVariable UUID id, @RequestBody @Valid TrainingRequestDTO dto) {
        return ResponseEntity.ok(trainingMapper.toResponseDTO(trainingService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Delete training", description = "Deletes a training that is not linked to sessions. Admin and HR only.")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        trainingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
