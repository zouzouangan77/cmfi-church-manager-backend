package org.cmfi.church.core.members;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "member_discipleship_history")
public class MemberDiscipleshipHistoryEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "disciple_id", nullable = false)
    public UUID discipleId;

    @Column(name = "discipler_id", nullable = false)
    public UUID disciplerId;

    @Column(name = "start_date", nullable = false)
    public LocalDate startDate;

    @Column(name = "end_date")
    public LocalDate endDate;

    @Column(nullable = false, length = 30)
    public String status = "ACTIVE";

    @Column(name = "handover_reason")
    public String handoverReason;

    @Column(name = "handed_over_by")
    public UUID handedOverBy;
}
