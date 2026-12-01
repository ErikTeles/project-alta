package br.com.alta.api.domain.jobPositionRequirement;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "job_position_requirements")
public class JobPositionRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "requirement_id", nullable = false, updatable = false)
    private UUID requirementId;

    // Se vai adicionar a relacional ou é outra maneira de fazer
    private UUID jobPositionId;

    @Column(name = "mandatory", nullable = false)
    private Boolean isMandatory;

}
