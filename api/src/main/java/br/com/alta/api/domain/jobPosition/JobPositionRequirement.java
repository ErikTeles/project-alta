package br.com.alta.api.domain.jobPosition;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "job_position_requirements")
public class JobPositionRequirement {

    @EmbeddedId
    private JobPositionRequirementId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("jobPositionId")
    @JoinColumn(
            name = "job_position_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_job_position_requirement_job_position")
    )
    private JobPosition jobPosition;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("requirementId")
    @JoinColumn(
            name = "requirement_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_job_position_requirement_requirement")
    )
    private Requirement requirement;

    @Column(name = "is_mandatory", nullable = false)
    private Boolean isMandatory;

    public JobPositionRequirement(JobPosition jobPosition, Requirement requirement, Boolean isMandatory) {
        this.jobPosition = jobPosition;
        this.requirement = requirement;
        this.isMandatory = isMandatory;
    }
}
