package org.cmfi.church.core.activities;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "absence_alerts")
public class AbsenceAlertEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "member_id", nullable = false)
    public UUID memberId;

    @Column(name = "consecutive_absences", nullable = false)
    public int consecutiveAbsences;

    @Column(name = "notified_leader_id")
    public UUID notifiedLeaderId;

    @Column(name = "notified_discipler_id")
    public UUID notifiedDisciplerId;

    @Column(nullable = false, length = 20)
    public String status = "OPEN";

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt = OffsetDateTime.now();
}
