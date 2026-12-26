-- V1: Organization, Cities, House Assemblies, Members & Discipleship

CREATE TABLE organizations (
    id UUID PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE cities (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    name VARCHAR(120) NOT NULL,
    country VARCHAR(100) NOT NULL,
    is_pilot BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE house_assemblies (
    id UUID PRIMARY KEY,
    city_id UUID NOT NULL REFERENCES cities(id),
    name VARCHAR(150) NOT NULL,
    neighborhood VARCHAR(150) NULL,
    meeting_place VARCHAR(255) NULL,
    usual_day VARCHAR(20) NULL,
    usual_time TIME NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE pastoral_leaderships (
    id UUID PRIMARY KEY,
    city_id UUID NOT NULL REFERENCES cities(id),
    user_id UUID NOT NULL,
    role_label VARCHAR(80) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NULL
);

CREATE TABLE members (
    id UUID PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    photo_url VARCHAR(500) NULL,
    phone VARCHAR(40) NULL,
    address VARCHAR(255) NULL,
    current_assembly_id UUID NOT NULL REFERENCES house_assemblies(id),
    current_discipler_id UUID NULL REFERENCES members(id),
    ecclesiastical_status VARCHAR(40) NOT NULL DEFAULT 'NEW_CONTACT',
    baptism_status VARCHAR(30) NOT NULL DEFAULT 'UNKNOWN',
    baptism_date DATE NULL,
    joined_at DATE NOT NULL DEFAULT CURRENT_DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_member_not_self_discipler CHECK (current_discipler_id <> id)
);

CREATE TABLE member_discipleship_history (
    id UUID PRIMARY KEY,
    disciple_id UUID NOT NULL REFERENCES members(id),
    discipler_id UUID NOT NULL REFERENCES members(id),
    start_date DATE NOT NULL,
    end_date DATE NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    handover_reason TEXT NULL,
    handed_over_by UUID NULL,
    CONSTRAINT chk_history_not_self CHECK (disciple_id <> discipler_id)
);

CREATE UNIQUE INDEX idx_active_disciple
    ON member_discipleship_history(disciple_id)
    WHERE status = 'ACTIVE';
