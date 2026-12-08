CREATE TABLE accounts (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id     BIGINT NOT NULL REFERENCES customers (id),
    balance         NUMERIC(19, 2) NOT NULL DEFAULT 0, -- 17 integer digits + 2 decimal places = 19 digits in total
    currency        VARCHAR(3) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT      accounts_balance_not_negative CHECK (balance >= 0),
    CONSTRAINT      accounts_currency_format CHECK (currency ~ '^[A-Z]{3}$') -- 3 capital letters
);