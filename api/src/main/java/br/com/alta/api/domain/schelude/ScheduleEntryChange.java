package br.com.alta.api.domain.schelude;

import br.com.alta.api.domain.shift.Shift;
import br.com.alta.api.domain.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "schedule_entry_changes")
public class ScheduleEntryChange {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "schedule_entry_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_schedule_entry_change_entry")
    )
    private ScheduleEntry scheduleEntry;

    // Valores anteriores à alteração
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "old_shift_id",
            foreignKey = @ForeignKey(name = "fk_schedule_entry_change_old_shift")
    )
    private Shift oldShift;

    @Enumerated(EnumType.STRING)
    @Column(name = "old_entry_type")
    private ScheduleEntryType oldEntryType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "changed_by",
            foreignKey = @ForeignKey(name = "fk_schedule_entry_change_changed_by")
    )
    private User changedBy;

    @Column(name = "reason")
    private String reason;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;
}
