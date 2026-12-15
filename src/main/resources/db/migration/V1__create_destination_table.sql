CREATE TABLE destinations (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL,
    estimated_cost INTEGER NOT NULL,
    travel_hours INTEGER NOT NULL,
    weather TEXT NOT NULL CHECK (weather IN ('Hot', 'Cold')),
    beach INTEGER NOT NULL CHECK (beach BETWEEN 1 AND 5),
    city INTEGER NOT NULL CHECK (city BETWEEN 1 AND 5),
    outdoors INTEGER NOT NULL CHECK (outdoors BETWEEN 1 AND 5),
    culture INTEGER NOT NULL CHECK (culture BETWEEN 1 AND 5),
    wellness INTEGER NOT NULL CHECK (wellness BETWEEN 1 AND 5),
    description TEXT,
    image_url TEXT
);