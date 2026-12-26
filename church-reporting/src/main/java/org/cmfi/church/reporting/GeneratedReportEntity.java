package org.cmfi.church.reporting;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "generated_reports")
public class GeneratedReportEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "report_type", nullable = false, length = 30)
    public String reportType;

    @Column(name = "scope_type", nullable = false, length = 30)
    public String scopeType;

    @Column(name = "scope_id", nullable = false)
    public UUID scopeId;

    @Column(name = "period_start", nullable = false)
    public LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    public LocalDate periodEnd;

    @Column(name = "generated_by_user_id", nullable = false)
    public UUID generatedByUserId;

    @Column(name = "generated_at", nullable = false)
    public OffsetDateTime generatedAt = OffsetDateTime.now();

    @Column(name = "export_format", nullable = false, length = 20)
    public String exportFormat = "PDF";

    @Column(name = "file_url", length = 500)
    public String fileUrl;
}
