CREATE TABLE IF NOT EXISTS payment_orders (
    id VARCHAR PRIMARY KEY,
    external_reference VARCHAR NOT NULL,
    debtor_iban VARCHAR NOT NULL,
    creditor_iban VARCHAR NOT NULL,
    amount NUMERIC(18,2) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    remittance_information VARCHAR,
    requested_execution_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    creation_date_time TIMESTAMPTZ NOT NULL,
    last_update_date_time TIMESTAMPTZ NOT NULL
);