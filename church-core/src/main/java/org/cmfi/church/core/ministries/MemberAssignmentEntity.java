package org.cmfi.church.core.ministries;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "member_assignments")
public class MemberAssignmentEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "member_id", nullable = false)
    public UUID memberId;

    @Column(name = "ministry_id")
    public UUID ministryId;

    @Column(name = "function_category", nullable = false, length = 30)
    public String functionCategory;

    @Column(name = "function_name", nullable = false, length = 100)
    public String functionName;

    @Column(name = "scope_type", nullable = false, length = 30)
    public String scopeType;

    @Column(name = "scope_id", nullable = false)
    public UUID scopeId;

    @Column(name = "start_date", nullable = false)
    public LocalDate startDate;

    @Column(name = "end_date")
    public LocalDate endDate;

    @Column(nullable = false, length = 20)
    public String status = "PENDING";

    @Column(name = "approved_by")
    public UUID approvedBy;

    @Column(name = "approved_at")
    public OffsetDateTime approvedAt;
}
