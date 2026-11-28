ALTER TABLE internship_placements
    ADD COLUMN sealed_envelope_status VARCHAR(20) NOT NULL DEFAULT 'NOT_RECEIVED',
    ADD COLUMN sealed_envelope_received_at TIMESTAMPTZ,
    ADD COLUMN sealed_envelope_received_by UUID REFERENCES users(id),
    ADD COLUMN sealed_envelope_note TEXT;

ALTER TABLE internship_placements
    ADD CONSTRAINT chk_sealed_envelope_status
    CHECK (sealed_envelope_status IN ('NOT_RECEIVED', 'RECEIVED', 'DEMO', 'NEEDS_CORRECTION'));
