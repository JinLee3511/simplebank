CREATE TABLE transfers (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    amount          NUMERIC(19, 2) NOT NULL,
    from_account_id BIGINT NOT NULL REFERENCES accounts (id),
    to_account_id   BIGINT NOT NULL REFERENCES accounts (id),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT transfers_amount_always_positive CHECK (amount > 0),
    CONSTRAINT transfers_from_to_id_different CHECK (from_account_id <> to_account_id)
);

CREATE TABLE activities (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id      BIGINT NOT NULL REFERENCES accounts (id),
    type            VARCHAR(20) NOT NULL,
    amount          NUMERIC(19, 2) NOT NULL,
    balance_after   NUMERIC(19, 2) NOT NULL,
    transfer_id     BIGINT REFERENCES transfers (id),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT activities_amount_always_positive CHECK (amount > 0),
    CONSTRAINT activities_balance_after_not_negative CHECK (balance_after >= 0)
);