package org.cmfi.church.core.members;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "member_status_history")
public class MemberStatusHistoryEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "member_id", nullable = false)
    public UUID memberId;

    @Column(name = "old_status", length = 40)
    public String oldStatus;

    @Column(name = "new_status", nullable = false, length = 40)
    public String newStatus;

    @Column(name = "changed_at", nullable = false)
    public OffsetDateTime changedAt = OffsetDateTime.now();

    @Column(name = "changed_by")
    public UUID changedBy;
}
