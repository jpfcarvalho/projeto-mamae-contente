package com.projeto.mamaecontente.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "admin_audit_event")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminAuditEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "occurred_at", nullable = false)
    @Builder.Default
    private LocalDateTime occurredAt = LocalDateTime.now();

    @Column(name = "actor_username", nullable = false, length = 150)
    private String actorUsername;

    @Column(name = "actor_name", length = 200)
    private String actorName;

    @Column(name = "actor_sub", length = 100)
    private String actorSub;

    @Column(name = "action", nullable = false, length = 30)
    private String action;

    @Column(name = "target_entity", nullable = false, length = 60)
    private String targetEntity;

    @Column(name = "target_id", length = 100)
    private String targetId;

    @Column(name = "target_label", nullable = false, length = 200)
    private String targetLabel;

    @Column(name = "details", length = 1000)
    private String details;
}
