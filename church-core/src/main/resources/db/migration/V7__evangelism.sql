-- V7: Evangelism Actions, Contacts & Followups

CREATE TABLE evangelism_actions (
    id UUID PRIMARY KEY,
    organizing_assembly_id UUID NULL REFERENCES house_assemblies(id),
    leader_member_id UUID NULL REFERENCES members(id),
    action_date DATE NOT NULL DEFAULT CURRENT_DATE,
    location VARCHAR(255) NULL,
    action_type VARCHAR(60) NOT NULL DEFAULT 'OUTREACH',
    people_met_count INT NOT NULL DEFAULT 0,
    new_contacts_count INT NOT NULL DEFAULT 0,
    summary TEXT NULL
);

CREATE TABLE evangelism_contacts (
    id UUID PRIMARY KEY,
    action_id UUID NULL REFERENCES evangelism_actions(id),
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(40) NULL,
    consent_recorded BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(30) NOT NULL DEFAULT 'TO_CONTACT',
    notes TEXT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE evangelism_followups (
    id UUID PRIMARY KEY,
    contact_id UUID NOT NULL REFERENCES evangelism_contacts(id),
    followup_type VARCHAR(30) NOT NULL,
    next_action_date DATE NULL,
    notes TEXT NULL,
    performed_by_user_id UUID NULL
);
