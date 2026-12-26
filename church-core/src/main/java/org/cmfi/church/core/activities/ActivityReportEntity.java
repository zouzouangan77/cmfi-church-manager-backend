package org.cmfi.church.core.activities;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "activity_reports")
public class ActivityReportEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "activity_id", nullable = false, unique = true)
    public UUID activityId;

    @Column(name = "author_user_id", nullable = false)
    public UUID authorUserId;

    @Column(nullable = false, length = 30)
    public String status = "DRAFT";

    @Column(name = "declared_headcount")
    public Integer declaredHeadcount;

    @Column(name = "content_summary")
    public String contentSummary;

    @Column(name = "correction_comment")
    public String correctionComment;

    @Column(name = "validated_by")
    public UUID validatedBy;

    @Column(name = "validated_at")
    public OffsetDateTime validatedAt;
}
