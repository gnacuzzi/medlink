CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS plpgsql;

CREATE TABLE IF NOT EXISTS patient_medical_coverage (
  id                        UUID default uuid_generate_v4(),
  name                      varchar(255) not null,
  plan                      varchar(255) not null,
  afiliate_number           varchar(50) not null unique,
  created_at                timestamp default now(),
  updated_at                timestamp default now(),
  primary key (id)
);

CREATE TABLE IF NOT EXISTS medic_info (
  id                        UUID default uuid_generate_v4(),
  license_number            varchar(50) not null unique,
  specialty                 varchar(50) not null,
  created_at                timestamp default now(),
  updated_at                timestamp default now(),
  primary key (id)
);

-- User role enum is created separately by DatabaseInitializer

CREATE TABLE IF NOT EXISTS users (
  id                        UUID default uuid_generate_v4(),
  id_number                 varchar(10) not null unique,
  first_name                varchar(64) not null,
  last_name                 varchar(64) not null,
  email                     varchar(80) not null unique,
  mobile                    varchar(20) not null unique,
  password_hash             text not null,
  role                      user_role not null,
  created_at                timestamp default now(),
  updated_at                timestamp default now(),
  medic_info_id             UUID unique,
  patient_coverage_id       UUID,
  primary key (id),
  foreign key (medic_info_id) references medic_info(id) on delete set null,
  foreign key (patient_coverage_id) references patient_medical_coverage(id) on delete set null
);

CREATE TABLE IF NOT EXISTS medic_office_locations (
  id                        UUID default uuid_generate_v4(),
  name                      varchar(64) not null,
  address                   varchar(128) not null,
  city                      varchar(64) not null,
  postal_code               varchar(10) not null,
  country                   varchar(64) not null,
  created_at                timestamp default now(),
  updated_at                timestamp default now(),
  primary key (id)
);

CREATE TABLE IF NOT EXISTS medics_offices (
    id                      UUID default uuid_generate_v4(),
    medic_id                UUID not null,
    office_location_id      UUID not null,
    primary key (id),
    unique (medic_id, office_location_id),
    foreign key (medic_id) references users(id),
    foreign key (office_location_id) references medic_office_locations(id)
);

CREATE TABLE IF NOT EXISTS appointments (
  id                        UUID default uuid_generate_v4(),
  medic_id                  UUID not null,
  patient_id                UUID not null,
  office_location_id        UUID,
  appointment_at            timestamp not null,
  reason                    text not null,
  created_at                timestamp default now(),
  updated_at                timestamp default now(),
  primary key (id),
  foreign key (medic_id) references users(id) on delete restrict,
  foreign key (patient_id) references users(id) on delete restrict,
  foreign key (office_location_id) references medic_office_locations(id) on delete set null
);

CREATE TABLE IF NOT EXISTS prescriptions (
  id                        UUID default uuid_generate_v4(),
  appointment_id            UUID not null,
  frequency                 varchar(255) not null,
  description               text not null,
  prescription_file         bytea not null,
  is_bought                 boolean default false,
  created_at                timestamp default now(),
  updated_at                timestamp default now(),
  primary key (id),
  foreign key (appointment_id) references appointments(id) on delete restrict
);

CREATE TABLE IF NOT EXISTS exams (
  id                        UUID default uuid_generate_v4(),
  appointment_id            UUID not null,
  description               text not null,
  order_file                bytea not null,
  result_file               bytea,
  created_at                timestamp default now(),
  updated_at                timestamp default now(),
  primary key (id),
  foreign key (appointment_id) references appointments(id) on delete restrict
);

-- Function set_updated_at is created separately by DatabaseInitializer

DROP TRIGGER IF EXISTS trg_medical_coverage_updated_at ON patient_medical_coverage;
CREATE TRIGGER trg_medical_coverage_updated_at
BEFORE UPDATE ON patient_medical_coverage
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

DROP TRIGGER IF EXISTS trg_medic_info_updated_at ON medic_info;
CREATE TRIGGER trg_medic_info_updated_at
BEFORE UPDATE ON medic_info
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

DROP TRIGGER IF EXISTS trg_users_updated_at ON users;
CREATE TRIGGER trg_users_updated_at
BEFORE UPDATE ON users
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

DROP TRIGGER IF EXISTS trg_medic_office_location_updated_at ON medic_office_locations;
CREATE TRIGGER trg_medic_office_location_updated_at
BEFORE UPDATE ON medic_office_locations
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

DROP TRIGGER IF EXISTS trg_appointments_updated_at ON appointments;
CREATE TRIGGER trg_appointments_updated_at
BEFORE UPDATE ON appointments
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

DROP TRIGGER IF EXISTS trg_prescription_updated_at ON prescriptions;
CREATE TRIGGER trg_prescription_updated_at
BEFORE UPDATE ON prescriptions
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

DROP TRIGGER IF EXISTS trg_exams_updated_at ON exams;
CREATE TRIGGER trg_exams_updated_at
BEFORE UPDATE ON exams
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();
