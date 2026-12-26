-- V5: Prayer Slot Logs (remplacement du Google Form "Compte rendu prière")

CREATE TABLE prayer_slot_logs (
    id UUID PRIMARY KEY,
    member_id UUID NOT NULL REFERENCES members(id),
    prayer_date DATE NOT NULL,
    slot_name VARCHAR(100) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    duration_minutes INT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_prayer_slot_time CHECK (end_time > start_time)
);
