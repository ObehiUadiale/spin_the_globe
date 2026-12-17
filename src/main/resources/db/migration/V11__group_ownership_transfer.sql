CREATE TABLE group_ownership_transfers (
    id BIGSERIAL PRIMARY KEY,
    group_id BIGINT NOT NULL REFERENCES trip_groups(id),
    from_user_id BIGINT NOT NULL REFERENCES users(id),
    to_user_id BIGINT NOT NULL REFERENCES users(id),
    transferred_at TIMESTAMP NOT NULL DEFAULT NOW()
);