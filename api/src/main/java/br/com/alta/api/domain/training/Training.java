package br.com.alta.api.domain.training;

import br.com.alta.api.domain.occupationalrecords.RecordType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "training")
public class Training {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "workload")
    private Integer workload;

    @Column(name = "validity_period")
    private Integer validityPeriod;

    @Column(name = "active")
    private Boolean active;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "record_type_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_training_record_type")
            )
            private RecordType recordType;

}
