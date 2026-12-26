-- V1: Identity, Roles, Scope-based Permissions & Audit Logs

CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(180) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    member_id UUID NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE roles (
    id UUID PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE user_roles (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    role_id UUID NOT NULL REFERENCES roles(id),
    scope_type VARCHAR(30) NOT NULL,
    scope_id UUID NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE audit_logs (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    action VARCHAR(50) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id UUID NOT NULL,
    details_json JSONB NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO roles (id, code, name) VALUES
    ('11111111-1111-1111-1111-111111111101', 'ADMIN_GENERAL', 'Administrateur général'),
    ('11111111-1111-1111-1111-111111111102', 'PASTORAL_COUPLE', 'Couple pastoral de ville'),
    ('11111111-1111-1111-1111-111111111103', 'CITY_SECRETARY', 'Secrétaire de ville'),
    ('11111111-1111-1111-1111-111111111104', 'ASSEMBLY_LEADER', 'Responsable d''assemblée'),
    ('11111111-1111-1111-1111-111111111105', 'TREASURER', 'Trésorier'),
    ('11111111-1111-1111-1111-111111111106', 'MINISTRY_LEADER', 'Responsable de ministère / commission'),
    ('11111111-1111-1111-1111-111111111107', 'EVENT_COORDINATOR', 'Coordinateur d''événement'),
    ('11111111-1111-1111-1111-111111111108', 'MEMBER', 'Membre');
