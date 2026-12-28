package br.com.alta.api.domain.occupationalrecords;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class TrainingCertificateRequestDTO {

    @NotNull(message = "O funcionário é obrigatório.")
    private UUID employeeId;

    @NotNull(message = "O treinamento é obrigatório.")
    private UUID trainingId;

    @NotNull(message = "A data de realização é obrigatória.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate performedAt;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expirationDate;
}
