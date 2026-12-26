-- V8: Isolation des assemblées par dirigeant de localité (pastoral_leadership_id)

ALTER TABLE house_assemblies
    ADD COLUMN pastoral_leadership_id UUID NULL REFERENCES pastoral_leaderships(id);
