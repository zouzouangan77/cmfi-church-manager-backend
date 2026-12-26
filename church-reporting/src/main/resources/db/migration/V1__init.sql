-- V1: Generated Reports & Snapshots

CREATE TABLE generated_reports (
    id UUID PRIMARY KEY,
    report_type VARCHAR(30) NOT NULL,
    scope_type VARCHAR(30) NOT NULL,
    scope_id UUID NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    generated_by_user_id UUID NOT NULL,
    generated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    export_format VARCHAR(20) NOT NULL DEFAULT 'PDF',
    file_url VARCHAR(500) NULL
);

CREATE TABLE report_snapshots (
    id UUID PRIMARY KEY,
    generated_report_id UUID NOT NULL REFERENCES generated_reports(id),
    metrics_json JSONB NOT NULL
);
