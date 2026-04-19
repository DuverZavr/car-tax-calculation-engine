-- Car Tax Calculator — core schema
-- Monetary amounts: NUMERIC(19,4)  (standard for financial systems, matches FIX/ISO 20022)
-- Rates / per-unit coefficients: NUMERIC(21,6)
-- Parameter values (weight kg, CO2 g/km): NUMERIC(12,3)

CREATE TABLE tax_rules (
    id              BIGSERIAL PRIMARY KEY,
    rule_type       VARCHAR(32) NOT NULL,
    description     TEXT,
    valid_from      DATE        NOT NULL,
    valid_to        DATE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT tax_rules_type_chk CHECK (rule_type IN ('MRB', 'BPM')),
    CONSTRAINT tax_rules_validity_chk CHECK (valid_to IS NULL OR valid_to > valid_from)
);

CREATE INDEX idx_tax_rules_type_validity
    ON tax_rules (rule_type, valid_from, valid_to);

-- One row = one contiguous bracket of a rule.
-- tax_amount(x) for x in [min_value, max_value) = fixed_amount + rate_per_unit * (x - min_value)
-- Use fuel_type to partition brackets by fuel (e.g. MRB petrol vs diesel).
CREATE TABLE tax_brackets (
    id              BIGSERIAL PRIMARY KEY,
    rule_id         BIGINT      NOT NULL REFERENCES tax_rules(id) ON DELETE CASCADE,
    parameter_type  VARCHAR(32) NOT NULL,
    fuel_type       VARCHAR(16),
    min_value       NUMERIC(12,3) NOT NULL,
    max_value       NUMERIC(12,3),
    rate_per_unit   NUMERIC(21,6) NOT NULL DEFAULT 0,
    fixed_amount    NUMERIC(19,4) NOT NULL DEFAULT 0,
    CONSTRAINT tax_brackets_param_chk    CHECK (parameter_type IN ('weight', 'co2')),
    CONSTRAINT tax_brackets_fuel_chk     CHECK (fuel_type IS NULL OR fuel_type IN ('petrol','diesel','electric')),
    CONSTRAINT tax_brackets_range_chk    CHECK (max_value IS NULL OR max_value > min_value),
    CONSTRAINT tax_brackets_min_nonneg   CHECK (min_value >= 0)
);

CREATE INDEX idx_tax_brackets_lookup
    ON tax_brackets (rule_id, parameter_type, fuel_type, min_value);

-- Dutch "opcenten" — provincial surcharge on MRB base amount, in percent.
CREATE TABLE province_surcharges (
    id              BIGSERIAL PRIMARY KEY,
    province        VARCHAR(64)   NOT NULL,
    percentage      NUMERIC(9,4)  NOT NULL,
    valid_from      DATE          NOT NULL,
    valid_to        DATE,
    CONSTRAINT province_surcharges_unique UNIQUE (province, valid_from),
    CONSTRAINT province_surcharges_pct_chk CHECK (percentage >= 0 AND percentage < 500),
    CONSTRAINT province_surcharges_validity_chk CHECK (valid_to IS NULL OR valid_to > valid_from)
);

CREATE INDEX idx_province_surcharges_lookup
    ON province_surcharges (province, valid_from, valid_to);
