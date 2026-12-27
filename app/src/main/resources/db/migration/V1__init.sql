-- Never edit this file after it has been applied. Add a new V2__*.sql instead.

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(100),                      -- filled in week 3 (BCrypt)
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- balance is whole yen. owner_id has no foreign key to users because
-- merchants and the bank clearing account own accounts too.
CREATE TABLE account (
    id       BIGSERIAL PRIMARY KEY,
    owner_id BIGINT      NOT NULL,
    type     VARCHAR(20) NOT NULL,                   -- USER_WALLET, MERCHANT, BANK_CLEARING
    balance  BIGINT      NOT NULL DEFAULT 0
        CONSTRAINT account_balance_not_negative CHECK (balance >= 0 OR type = 'BANK_CLEARING'),
    version  BIGINT      NOT NULL DEFAULT 0          -- optimistic locking
);
