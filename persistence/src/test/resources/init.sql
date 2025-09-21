SET DATABASE SQL SYNTAX PGS TRUE;

DROP DOMAIN IF EXISTS uuid;
DROP DOMAIN IF EXISTS text;
DROP DOMAIN IF EXISTS bytea;

CREATE DOMAIN uuid  AS VARCHAR(36);
CREATE DOMAIN text AS LONGVARCHAR;
CREATE DOMAIN bytea AS BLOB;

DROP FUNCTION IF EXISTS now;
CREATE FUNCTION now() RETURNS TIMESTAMP
    RETURN CURRENT_TIMESTAMP;

DROP FUNCTION IF EXISTS uuid_generate_v4;
CREATE FUNCTION uuid_generate_v4() RETURNS VARCHAR(36)
    RETURN UUID(UUID()); -- Para que lo genere con guiones

-- Table definitions adapted for HSQLDB from schema.sql

CREATE TABLE IF NOT EXISTS users (
  id                        uuid,
  id_number                 varchar(10) not null unique,
  first_name                varchar(64) not null,
  last_name                 varchar(64) not null,
  date_of_birth             date not null,
  email                     varchar(80) not null unique,
  mobile                    varchar(20) not null unique,
  password_hash             text not null,
  created_at                timestamp default now(),
  updated_at                timestamp default now(),
  primary key (id)
);

CREATE TABLE IF NOT EXISTS patients (
  id                        uuid,
  user_id                   uuid unique not null,
  coverage_name             varchar(255) not null,
  coverage_plan             varchar(255) not null,
  affiliate_number          varchar(50) not null unique,
  created_at                timestamp default now(),
  updated_at                timestamp default now(),
  primary key (id),
  foreign key (user_id) references users(id) on delete restrict
);

CREATE TABLE IF NOT EXISTS medics (
  id                        uuid,
  user_id                   uuid unique not null,
  license_number            varchar(50) not null unique,
  specialty                 varchar(50) not null,
  created_at                timestamp,
  updated_at                timestamp,
  primary key (id),
  foreign key (user_id) references users(id) on delete restrict
);

CREATE TABLE IF NOT EXISTS medic_office_locations (
  id                        uuid,
  name                      varchar(64) not null,
  address                   varchar(128) not null,
  city                      varchar(64) not null,
  postal_code               varchar(10) not null,
  country                   varchar(64) not null,
  created_at                timestamp,
  updated_at                timestamp,
  primary key (id)
);

CREATE TABLE IF NOT EXISTS files (
  id                        uuid,
  name                      varchar(255) not null,
  content                   bytea,
  parent_folder             uuid,
  created_at                timestamp,
  updated_at                timestamp,
  primary key (id),
  foreign key (parent_folder) references files(id) on delete cascade
);

CREATE TABLE IF NOT EXISTS exams (
  id                        uuid,
  patient_id                uuid not null,
  medic_id                  uuid not null,
  type                      varchar(100) not null,
  description               text,
  order_folder_id           uuid not null,
  results_folder_id         uuid not null,
  created_at                timestamp,
  updated_at                timestamp,
  primary key (id),
  foreign key (patient_id) references patients(id) on delete restrict,
  foreign key (medic_id) references medics(id) on delete restrict,
  foreign key (order_folder_id) references files(id) on delete restrict,
  foreign key (results_folder_id) references files(id) on delete restrict
);

CREATE TABLE IF NOT EXISTS exam_links (
  id                        uuid,
  exam_id                   uuid not null,
  link                      varchar(255) not null unique,
  expires_at                timestamp not null,
  created_at                timestamp,
  updated_at                timestamp,
  primary key (id),
  foreign key (exam_id) references exams(id) on delete cascade
);
