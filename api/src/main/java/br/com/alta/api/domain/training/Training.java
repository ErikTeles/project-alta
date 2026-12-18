package br.com.alta.api.domain.training;

import br.com.alta.api.domain.occupationalrecords.RecordType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "record_type_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_training_record_type")
    )
    private RecordType recordType;

}
