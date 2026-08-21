CREATE TABLE placeholder_cards (
    id BIGSERIAL PRIMARY KEY,
    customer_id UUID NOT NULL,
    account_id UUID NOT NULL
);

CREATE TABLE placeholder_payments (
    id BIGSERIAL PRIMARY KEY,
    customer_id UUID NOT NULL,
    account_id UUID NOT NULL
);
