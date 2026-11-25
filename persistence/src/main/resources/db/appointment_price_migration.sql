ALTER TABLE medics
ADD COLUMN IF NOT EXISTS appointment_price NUMERIC(10, 2) NOT NULL DEFAULT 0;

CREATE TABLE IF NOT EXISTS medic_accepted_coverages (
    medic_id uuid NOT NULL REFERENCES medics(id) ON DELETE CASCADE,
    coverage_name varchar(100) NOT NULL,
    PRIMARY KEY (medic_id, coverage_name)
);
