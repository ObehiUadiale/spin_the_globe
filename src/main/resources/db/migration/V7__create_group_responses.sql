CREATE TABLE group_responses (
    id BIGSERIAL PRIMARY KEY,
    group_id BIGINT NOT NULL REFERENCES trip_groups(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    budget VARCHAR(50) NOT NULL,
    weather VARCHAR(10) NOT NULL CHECK (weather IN ('Any', 'Hot', 'Cold')),
    travel_hours INTEGER NOT NULL CHECK (travel_hours BETWEEN 1 AND 24),
    travel_month INTEGER NOT NULL CHECK (travel_month BETWEEN 1 AND 12),
    beach INTEGER NOT NULL CHECK (beach BETWEEN 1 AND 5),
    city INTEGER NOT NULL CHECK (city BETWEEN 1 AND 5),
    outdoors INTEGER NOT NULL CHECK (outdoors BETWEEN 1 AND 5),
    culture INTEGER NOT NULL CHECK (culture BETWEEN 1 AND 5),
    wellness INTEGER NOT NULL CHECK (wellness BETWEEN 1 AND 5),
    submitted_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (group_id, user_id)
);