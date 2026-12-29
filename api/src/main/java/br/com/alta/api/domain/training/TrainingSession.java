package br.com.alta.api.domain.training;

import br.com.alta.api.domain.instructor.Instructor;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "training_sessions")
public class TrainingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @NotNull
    @Positive
    @Column(name = "workload", nullable = false)
    private Integer workload;

    @Column(name = "location")
    private String location;

    @Column(name = "capacity")
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TrainingStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "training_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_training_session_training")
    )
    private Training training;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "training_session_instructors",
            joinColumns = @JoinColumn(
                    name = "training_session_id",
                    nullable = false,
                    foreignKey = @ForeignKey(name = "fk_training_session_instructors_session")
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "instructor_id",
                    nullable = false,
                    foreignKey = @ForeignKey(name = "fk_training_session_instructors_instructor")
            ),
            uniqueConstraints = @UniqueConstraint(
                    name = "uk_training_session_instructors",
                    columnNames = {"training_session_id", "instructor_id"}
            )
    )
    private Set<Instructor> instructors = new HashSet<>();
}