SET DATABASE SQL SYNTAX PGS TRUE;

CREATE DOMAIN uuid AS VARCHAR(36);
CREATE DOMAIN text AS CLOB;
CREATE DOMAIN bytea AS BLOB;

--no se si esto esta bien, chequear
--DROP FUNCTION IF EXISTS now;
--CREATE FUNCTION now() RETURNS TIMESTAMP
--    RETURN CURRENT_TIMESTAMP;

--no se si esto esta bien, chequear
--DROP FUNCTION IF EXISTS uuid_generate_v4;
--CREATE FUNCTION uuid_generate_v4() RETURNS VARCHAR(36)
--    RETURN CAST(RANDOM_UUID() AS VARCHAR(36));

--los triggers tampoco van a funcionar creo
