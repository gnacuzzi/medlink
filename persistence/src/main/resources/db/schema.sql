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
    appointment_price         numeric(10, 2) not null default 0,
    created_at                timestamp default now(),
    updated_at                timestamp default now(),
    primary key (id),
    foreign key (user_id) references users(id) on delete restrict
);

CREATE TABLE IF NOT EXISTS medic_accepted_coverages (
    medic_id                  uuid not null,
    coverage_name             varchar(100) not null,
    primary key (medic_id, coverage_name),
    foreign key (medic_id) references medics(id) on delete cascade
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

CREATE TABLE IF NOT EXISTS request_prescriptions (
    id                        UUID default uuid_generate_v4(),
    old_prescription_id       UUID not null,
    new_prescription_id       UUID,
    medic_id                  UUID not null,
    patient_id                UUID not null,
    patient_reason            text not null,
    doctor_notes              text,
    status                    varchar(20) not null default 'PENDING',
    created_at                timestamp default now(),
    updated_at                timestamp default now(),
    primary key (id),
    foreign key (old_prescription_id) references prescriptions(id) on delete restrict,
    foreign key (new_prescription_id) references prescriptions(id) on delete set null,
    foreign key (medic_id) references medics(id) on delete restrict,
    foreign key (patient_id) references patients(id) on delete restrict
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
     status                    varchar(20) not null default 'PENDING_PATIENT',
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
