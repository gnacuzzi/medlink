ALTER TABLE medics
ADD COLUMN IF NOT EXISTS appointment_price NUMERIC(10, 2) NOT NULL DEFAULT 0;

UPDATE medics
SET appointment_price = 30000
WHERE appointment_price = 0;