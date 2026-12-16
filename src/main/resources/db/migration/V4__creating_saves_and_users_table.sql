CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  username varchar(50) NOT NULL UNIQUE,
  enabled boolean NOT NULL
);

CREATE TABLE saves (
id BIGSERIAL PRIMARY KEY,
user_id BIGINT NOT NULL REFERENCES users(id),
destination_id BIGINT NOT NULL REFERENCES destinations(id),
match_percentage INTEGER NOT NULL CHECK (match_percentage BETWEEN 0 AND 100),
travel_month VARCHAR(30),
weather VARCHAR(30),
flight_duration VARCHAR(30),
preferences TEXT,
created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
)