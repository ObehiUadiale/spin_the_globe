ALTER TABLE users ADD COLUMN zitadel_sub VARCHAR(255);
ALTER TABLE users ADD CONSTRAINT users_zitadel_sub_unique UNIQUE (zitadel_sub);
ALTER TABLE users ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT NOW();
