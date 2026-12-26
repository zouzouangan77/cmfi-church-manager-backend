-- V2: Member Assembly/Status History, Ministries & Assignments

CREATE TABLE member_assembly_history (
    id UUID PRIMARY KEY,
    member_id UUID NOT NULL REFERENCES members(id),
    from_assembly_id UUID NULL REFERENCES house_assemblies(id),
    to_assembly_id UUID NOT NULL REFERENCES house_assemblies(id),
    transfer_date DATE NOT NULL DEFAULT CURRENT_DATE,
    reason TEXT NULL,
    recorded_by UUID NULL
);

CREATE TABLE member_status_history (
    id UUID PRIMARY KEY,
    member_id UUID NOT NULL REFERENCES members(id),
    old_status VARCHAR(40) NULL,
    new_status VARCHAR(40) NOT NULL,
    changed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    changed_by UUID NULL
);

CREATE TABLE ministries (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL REFERENCES organizations(id),
    name VARCHAR(120) NOT NULL,
    description TEXT NULL
);

CREATE TABLE member_assignments (
    id UUID PRIMARY KEY,
    member_id UUID NOT NULL REFERENCES members(id),
    ministry_id UUID NULL REFERENCES ministries(id),
    function_category VARCHAR(30) NOT NULL,
    function_name VARCHAR(100) NOT NULL,
    scope_type VARCHAR(30) NOT NULL,
    scope_id UUID NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    approved_by UUID NULL,
    approved_at TIMESTAMPTZ NULL
);
