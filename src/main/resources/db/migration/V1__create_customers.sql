CREATE TABLE customers (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- BIGINT == Long
    email           VARCHAR(254) NOT NULL UNIQUE CHECK (lower(email) = email), -- lower case only (alice@gmail.com = Alice@gmail.com)
    name            VARCHAR(100) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(), -- only created once
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now() -- only created once
);