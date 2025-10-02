--CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
--CREATE EXTENSION IF NOT EXISTS plpgsql;

CREATE TABLE IF NOT EXISTS users (
     id                        UUID default uuid_generate_v4(),
     id_number                 varchar(10) not null unique,
     first_name                varchar(64) not null,
     last_name                 varchar(64) not null,
     date_of_birth             date not null,
     email                     varchar(80) not null unique,
     mobile                    varchar(20) not null unique,
     password_hash             text not null,
     locale                    varchar(5) not null default 'en',
     created_at                timestamp default now(),
     updated_at                timestamp default now(),
     primary key (id)
);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    token         VARCHAR(128) PRIMARY KEY,
    user_id       UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at    TIMESTAMP NOT NULL DEFAULT NOW(),
    expires_at    TIMESTAMP NOT NULL,
    used_at       TIMESTAMP NULL
);

--CREATE INDEX IF NOT EXISTS prt_user_id_idx ON password_reset_tokens(user_id);


CREATE TABLE IF NOT EXISTS patients (
    id                        UUID default uuid_generate_v4(),
    user_id                   UUID unique not null,
    coverage_name             varchar(255) not null,
    coverage_plan             varchar(255) not null,
    affiliate_number           varchar(50) not null unique,
    created_at                timestamp default now(),
    updated_at                timestamp default now(),
    primary key (id),
    foreign key (user_id) references users(id) on delete restrict
);

CREATE TABLE IF NOT EXISTS medics (
    id                        UUID default uuid_generate_v4(),
    user_id                   UUID unique not null,
    license_number            varchar(50) not null unique,
    specialty                 varchar(50) not null,
    name                      varchar(64),
    address                   varchar(128),
    city                      varchar(64),
    postal_code               varchar(10),
    country                   varchar(64),
    appointment_duration      time not null default time '00:30:00',
    created_at                timestamp default now(),
    updated_at                timestamp default now(),
    primary key (id),
    foreign key (user_id) references users(id) on delete restrict
);

CREATE TABLE IF NOT EXISTS appointments (
    id                        UUID default uuid_generate_v4(),
    medic_id                  UUID not null,
    patient_id                UUID not null,
    appointment_at            timestamp not null,
    reason                    text not null,
    duration                  time,
    created_at                timestamp default now(),
    updated_at                timestamp default now(),
    primary key (id),
    foreign key (medic_id) references medics(id) on delete restrict,
    foreign key (patient_id) references patients(id) on delete restrict
);

-- Folder system tables

CREATE TABLE IF NOT EXISTS folders (
    id                        UUID default uuid_generate_v4(),
    created_at                timestamp default now(),
    updated_at                timestamp default now(),
    primary key (id)
);

CREATE TABLE IF NOT EXISTS folder_files (
    id                        UUID default uuid_generate_v4(),
    folder_id                 UUID not null,
    filename                  varchar(255) not null,
    file                      bytea not null,
    created_at                timestamp default now(),
    updated_at                timestamp default now(),
    primary key (id),
    foreign key (folder_id) references folders(id) on delete cascade
);

CREATE TABLE IF NOT EXISTS prescriptions (
     id                        UUID default uuid_generate_v4(),
     patient_id                UUID not null,
     medic_id                  UUID not null,
     appointment_id            UUID,
     frequency                 varchar(255) not null,
     description               text not null,
     prescription_folder_id    UUID not null,
     is_bought                 boolean default false,
     created_at                timestamp default now(),
     updated_at                timestamp default now(),
     primary key (id),
     foreign key (appointment_id) references appointments(id) on delete set null,
     foreign key (patient_id) references patients(id) on delete restrict,
     foreign key (medic_id) references medics(id) on delete restrict,
     foreign key (prescription_folder_id) references folders(id) on delete restrict
);

CREATE TABLE IF NOT EXISTS exams (
     id                        UUID default uuid_generate_v4(),
     appointment_id            UUID,
     patient_id                UUID not null,
     medic_id                  UUID not null,
     description               text not null,
     type                      varchar(64),
     order_folder_id           UUID not null,
     result_folder_id          UUID,
     result_response           text,
     created_at                timestamp default now(),
     updated_at                timestamp default now(),
     primary key (id),
     foreign key (appointment_id) references appointments(id) on delete set null,
     foreign key (patient_id) references patients(id) on delete restrict,
     foreign key (medic_id) references medics(id) on delete restrict,
     foreign key (order_folder_id) references folders(id) on delete restrict,
     foreign key (result_folder_id) references folders(id) on delete restrict
);

CREATE TABLE IF NOT EXISTS exam_links (
      id                        UUID default uuid_generate_v4(),
      exam_id                   UUID not null,
      link                      text not null,
      expires_at                timestamp not null,
      created_at                timestamp default now(),
      updated_at                timestamp default now(),
      primary key (id),
      foreign key (exam_id) references exams(id) on delete cascade
);

CREATE TABLE IF NOT EXISTS schedules (
     id                        UUID default uuid_generate_v4(),
     medic_id                  UUID not null,
     weekday                   varchar(12) not null check (weekday in (
                                                                       'MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY'
         )),
     start_time                time not null,
     end_time                  time not null,
     created_at                timestamp default now(),
     updated_at                timestamp default now(),
     primary key (id),
     foreign key (medic_id) references medics(id) on delete cascade
);
/*
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS trigger AS 'BEGIN new.updated_at = now(); RETURN new; END;' LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_patients_updated_at ON patients;
CREATE TRIGGER trg_patients_updated_at
BEFORE UPDATE ON patients
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

DROP TRIGGER IF EXISTS trg_medics_updated_at ON medics;
CREATE TRIGGER trg_medics_updated_at
BEFORE UPDATE ON medics
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

DROP TRIGGER IF EXISTS trg_users_updated_at ON users;
CREATE TRIGGER trg_users_updated_at
BEFORE UPDATE ON users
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

DROP TRIGGER IF EXISTS trg_exam_links_updated_at ON exam_links;
CREATE TRIGGER trg_exam_links_updated_at
BEFORE UPDATE ON exam_links
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

DROP TRIGGER IF EXISTS trg_schedules_updated_at ON schedules;
CREATE TRIGGER trg_schedules_updated_at
BEFORE UPDATE ON schedules
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

 */