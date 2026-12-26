-- V4: Prayer Requests, Updates, Activities Link, Testimonies & Thanksgiving Records

CREATE TABLE prayer_requests (
    id UUID PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(40) NOT NULL,
    confidentiality VARCHAR(30) NOT NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'NEW',
    formulated_at DATE NOT NULL DEFAULT CURRENT_DATE,
    answered_at DATE NULL,
    testimony_communicated_at DATE NULL,
    origin_assembly_id UUID NULL REFERENCES house_assemblies(id),
    concerned_member_id UUID NULL REFERENCES members(id),
    created_by_user_id UUID NOT NULL,
    assigned_to_user_id UUID NULL
);

CREATE TABLE prayer_request_updates (
    id UUID PRIMARY KEY,
    prayer_request_id UUID NOT NULL REFERENCES prayer_requests(id),
    update_note TEXT NOT NULL,
    new_status VARCHAR(40) NULL,
    updated_by_user_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE prayer_request_activities (
    prayer_request_id UUID NOT NULL REFERENCES prayer_requests(id),
    activity_id UUID NOT NULL REFERENCES activities(id),
    PRIMARY KEY (prayer_request_id, activity_id)
);

CREATE TABLE testimonies (
    id UUID PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    prayer_request_id UUID NULL REFERENCES prayer_requests(id),
    origin_assembly_id UUID NULL REFERENCES house_assemblies(id),
    declarant_name VARCHAR(150) NULL,
    event_date DATE NULL,
    communicated_at DATE NOT NULL DEFAULT CURRENT_DATE,
    confidentiality VARCHAR(30) NOT NULL
);

CREATE TABLE thanksgiving_records (
    id UUID PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    prayer_request_id UUID NULL REFERENCES prayer_requests(id),
    origin_assembly_id UUID NULL REFERENCES house_assemblies(id),
    declarant_name VARCHAR(150) NULL,
    event_date DATE NULL,
    communicated_at DATE NOT NULL DEFAULT CURRENT_DATE,
    confidentiality VARCHAR(30) NOT NULL
);
