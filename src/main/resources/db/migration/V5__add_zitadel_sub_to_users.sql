ALTER TABLE users ADD COLUMN zitadel_sub VARCHAR(255);
ALTER TABLE users ADD CONSTRAINT users_zitadel_sub_unique UNIQUE (zitadel_sub);
ALTER TABLE users ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT NOW();

---- TEMPORARY FOR LOCAL TESTING: replace with the ALTER version before the PR
--CREATE TABLE users (
--    id BIGSERIAL PRIMARY KEY,
--    username VARCHAR(255) NOT NULL UNIQUE,
--    enabled BOOLEAN NOT NULL DEFAULT TRUE,
--    zitadel_sub VARCHAR(255) UNIQUE,
--    created_at TIMESTAMP NOT NULL DEFAULT NOW()
--);