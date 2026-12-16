CREATE TABLE group_invitations (
    id BIGSERIAL PRIMARY KEY,
    group_id BIGINT NOT NULL REFERENCES trip_groups(id),
    inviter_id BIGINT NOT NULL REFERENCES users(id),
    invitee_id BIGINT NOT NULL REFERENCES users(id),
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED')),
    invited_at TIMESTAMP NOT NULL DEFAULT NOW(),
    responded_at TIMESTAMP
);

-- only one pending invite per person per group
CREATE UNIQUE INDEX one_pending_invite
    ON group_invitations (group_id, invitee_id) WHERE status = 'PENDING';