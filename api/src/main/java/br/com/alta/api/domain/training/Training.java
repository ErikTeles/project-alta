package br.com.alta.api.domain.training;

import br.com.alta.api.domain.requirement.Requirement;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "trainings")
public class Training {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", length = 2000)
    private String description;

    @NotNull
    @Positive
    @Column(name = "workload", nullable = false)
    private Integer workload;

    @Column(name = "validity_period")
    private Integer validityPeriod;

    @NotNull
    @Column(name = "active", nullable = false)
    private Boolean active;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "training_requirements",
            joinColumns = @JoinColumn(
                    name = "training_id",
                    nullable = false,
                    foreignKey = @ForeignKey(name = "fk_training_requirement_training")
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "requirement_id",
                    nullable = false,
                    foreignKey = @ForeignKey(name = "fk_training_requirement_requirement")
            )
    )
    private Set<Requirement> requirements = new HashSet<>();
}
