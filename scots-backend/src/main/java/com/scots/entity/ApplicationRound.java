package com.scots.entity;

import com.scots.enums.RoundResult;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.LocalDateTime;

@Entity
@Table(name = "application_rounds", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"application_id", "round_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ApplicationRound extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "round_id", nullable = false)
    private Round round;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RoundResult result = RoundResult.PENDING;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "evaluated_at")
    private LocalDateTime evaluatedAt;
}
