package br.com.alta.api.domain.jobPosition;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "requirements")
public class Requirement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", length = 2000)
    private String description;

    @OneToMany(mappedBy = "requirement")
    private Set<JobPositionRequirement> jobPositions = new HashSet<>();

    public Requirement(String name, String description) {
    this.name = name;
    this.description = description;
    }

    public void update(String name, String description) {
    this.name = name;
    this.description = description;
    }
}
