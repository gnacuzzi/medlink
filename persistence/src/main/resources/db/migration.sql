BEGIN;

-- 1) Schedules nuevo (simple) con medic_id directo
CREATE TABLE schedules_new (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    medic_id    UUID NOT NULL REFERENCES medics(id) ON DELETE CASCADE,
    weekday     VARCHAR(12) NOT NULL CHECK (weekday IN
                  ('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY')),
    start_time  TIME NOT NULL,
    end_time    TIME NOT NULL,
    created_at  TIMESTAMP DEFAULT now(),
    updated_at  TIMESTAMP DEFAULT now()
);

-- 2) Migrar datos desde schedules viejo -> schedules_new
-- schedules viejo: referencia medics_offices(id)
-- medics_offices enlaza con medics (medic_id)
INSERT INTO schedules_new (id, medic_id, weekday, start_time, end_time, created_at, updated_at)
SELECT s.id, mo.medic_id, s.weekday, s.start_time, s.end_time, s.created_at, s.updated_at
FROM schedules s
JOIN medics_offices mo ON mo.id = s.medic_office_id;

-- 3) Triggers: bajar los viejos para poder dropear tablas
DROP TRIGGER IF EXISTS trg_schedules_updated_at ON schedules;
DROP TRIGGER IF EXISTS trg_medic_office_location_updated_at ON medic_office_locations;

-- 4) Reemplazar la tabla schedules
DROP TABLE schedules;
ALTER TABLE schedules_new RENAME TO schedules;

-- 5) Appointments: remover office_location_id + FK
ALTER TABLE appointments
    DROP CONSTRAINT IF EXISTS appointments_office_location_id_fkey,
    DROP COLUMN IF EXISTS office_location_id;

-- 6) Medics: agregar columnas nuevas
ALTER TABLE medics
    ADD COLUMN IF NOT EXISTS name                 VARCHAR(64),
    ADD COLUMN IF NOT EXISTS address              VARCHAR(128),
    ADD COLUMN IF NOT EXISTS city                 VARCHAR(64),
    ADD COLUMN IF NOT EXISTS postal_code          VARCHAR(10),
    ADD COLUMN IF NOT EXISTS country              VARCHAR(64),
    ADD COLUMN IF NOT EXISTS appointment_duration TIME;

-- 7) Completar medics.name desde users (si falta)
UPDATE medics m
SET name = COALESCE(m.name, u.first_name || ' ' || u.last_name)
FROM users u
WHERE u.id = m.user_id;

-- 8) Setear un valor por defecto razonable para appointment_duration si está NULL
UPDATE medics SET appointment_duration = TIME '00:30:00' WHERE appointment_duration IS NULL;

-- 9) Exams: ya existe result_response TEXT en tu schema actual (no hacer nada)
-- (Si no existiera en tu base real por estar desfasada, descomentá la siguiente línea)
ALTER TABLE exams ADD COLUMN IF NOT EXISTS result_response TEXT;

-- 10) Eliminar tablas de oficinas que ya no se usan
DROP TABLE IF EXISTS medics_offices;
DROP TABLE IF EXISTS medic_office_locations;

-- 11) Recrear trigger updated_at para schedules (equivalente al que ya usás en otras tablas)
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS trigger AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_schedules_updated_at
BEFORE UPDATE ON schedules
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

-- 12) Agregar campo duration a appointments
ALTER TABLE appointments
    ADD COLUMN IF NOT EXISTS duration TIME;

-- 13) Setear duration en appointments existentes basado en el medic
UPDATE appointments a
SET duration = m.appointment_duration
FROM medics m
WHERE m.id = a.medic_id;

COMMIT;
