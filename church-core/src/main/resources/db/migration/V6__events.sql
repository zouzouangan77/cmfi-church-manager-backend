-- V6: Events, Participating Cities/Assemblies, Teams & Assignments

CREATE TABLE events (
    id UUID PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    level VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    location VARCHAR(255) NULL,
    coordinator_user_id UUID NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PLANNED'
);

CREATE TABLE event_cities (
    event_id UUID NOT NULL REFERENCES events(id),
    city_id UUID NOT NULL REFERENCES cities(id),
    PRIMARY KEY (event_id, city_id)
);

CREATE TABLE event_assemblies (
    event_id UUID NOT NULL REFERENCES events(id),
    assembly_id UUID NOT NULL REFERENCES house_assemblies(id),
    PRIMARY KEY (event_id, assembly_id)
);

CREATE TABLE event_teams (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES events(id),
    name VARCHAR(100) NOT NULL
);

CREATE TABLE event_assignments (
    id UUID PRIMARY KEY,
    team_id UUID NOT NULL REFERENCES event_teams(id),
    member_id UUID NOT NULL REFERENCES members(id),
    assignment_mode VARCHAR(30) NOT NULL DEFAULT 'DIRECT',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    mission_description TEXT NULL
);
