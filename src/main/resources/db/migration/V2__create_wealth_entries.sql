CREATE TABLE wealth_entries (
    id UUID PRIMARY KEY,
    observed_on DATE NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    currency CHAR(3) NOT NULL,
    source VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_wealth_entries_observed_currency UNIQUE (observed_on, currency),
    CONSTRAINT ck_wealth_entries_currency CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE INDEX idx_wealth_entries_observed_on
    ON wealth_entries (observed_on);

COMMENT ON TABLE wealth_entries IS 'Point-in-time wealth snapshots used for reporting.';
COMMENT ON COLUMN wealth_entries.observed_on IS 'Date of the wealth snapshot.';
COMMENT ON COLUMN wealth_entries.amount IS 'Wealth amount stored with fixed-point precision.';
COMMENT ON COLUMN wealth_entries.currency IS 'ISO 4217 currency code.';
COMMENT ON COLUMN wealth_entries.source IS 'Import or document source identifier.';
