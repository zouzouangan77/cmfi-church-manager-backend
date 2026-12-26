-- V3: Activities, Sessions, Reports, Attendance, Absence Alerts & Pastoral Visits

CREATE TABLE activities (
    id UUID PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    activity_type VARCHAR(50) NOT NULL,
    organizing_assembly_id UUID NULL REFERENCES house_assemblies(id),
    city_id UUID NOT NULL REFERENCES cities(id),
    event_id UUID NULL,
    activity_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NULL,
    location VARCHAR(255) NULL,
    speaker_name VARCHAR(150) NULL,
    theme VARCHAR(200) NULL,
    bible_references VARCHAR(255) NULL,
    teaching_summary TEXT NULL,
    has_breaking_of_bread BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE activity_sessions (
    id UUID PRIMARY KEY,
    activity_id UUID NOT NULL REFERENCES activities(id),
    sequence_order INT NOT NULL,
    session_type VARCHAR(50) NOT NULL,
    start_time TIME NULL,
    end_time TIME NULL,
    leader_name VARCHAR(150) NULL,
    summary TEXT NULL
);

CREATE TABLE activity_reports (
    id UUID PRIMARY KEY,
    activity_id UUID NOT NULL UNIQUE REFERENCES activities(id),
    author_user_id UUID NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    declared_headcount INT NULL,
    content_summary TEXT NULL,
    correction_comment TEXT NULL,
    validated_by UUID NULL,
    validated_at TIMESTAMPTZ NULL
);

CREATE TABLE activity_attendance (
    id UUID PRIMARY KEY,
    activity_id UUID NOT NULL REFERENCES activities(id),
    member_id UUID NOT NULL REFERENCES members(id),
    status VARCHAR(30) NOT NULL,
    participated_breaking_of_bread BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (activity_id, member_id)
);

CREATE TABLE absence_alerts (
    id UUID PRIMARY KEY,
    member_id UUID NOT NULL REFERENCES members(id),
    consecutive_absences INT NOT NULL,
    notified_leader_id UUID NULL,
    notified_discipler_id UUID NULL REFERENCES members(id),
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE pastoral_visits (
    id UUID PRIMARY KEY,
    member_id UUID NOT NULL REFERENCES members(id),
    alert_id UUID NULL REFERENCES absence_alerts(id),
    visited_by_user_id UUID NOT NULL,
    visit_date DATE NOT NULL,
    visit_type VARCHAR(30) NOT NULL,
    confidentiality VARCHAR(30) NOT NULL DEFAULT 'RESTRICTED',
    notes TEXT NULL
);
