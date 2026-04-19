-- Seed data: approximated Dutch 2024 MRB + BPM rates and provincial opcenten.
-- Source: Belastingdienst public tax tables

-- ---------------------------------------------------------------------------
-- Provincial surcharges (opcenten), effective 2024
-- ---------------------------------------------------------------------------
INSERT INTO province_surcharges (province, percentage, valid_from, valid_to) VALUES
    ('Drenthe',        92.0000, DATE '2024-01-01', NULL),
    ('Flevoland',      85.6000, DATE '2024-01-01', NULL),
    ('Friesland',      89.4000, DATE '2024-01-01', NULL),
    ('Gelderland',     89.2000, DATE '2024-01-01', NULL),
    ('Groningen',      95.9000, DATE '2024-01-01', NULL),
    ('Limburg',        77.9000, DATE '2024-01-01', NULL),
    ('Noord-Brabant',  77.8000, DATE '2024-01-01', NULL),
    ('Noord-Holland',  67.9000, DATE '2024-01-01', NULL),
    ('Overijssel',     79.9000, DATE '2024-01-01', NULL),
    ('Utrecht',        74.5000, DATE '2024-01-01', NULL),
    ('Zeeland',        89.1000, DATE '2024-01-01', NULL),
    ('Zuid-Holland',   91.4000, DATE '2024-01-01', NULL);

-- ---------------------------------------------------------------------------
-- MRB — quarterly base amount by weight + fuel type (annual = 4 × quarterly,
-- then multiplied by (1 + opcenten/100)). Brackets store the piecewise-linear
-- function: amount = fixed_amount + rate_per_unit * (weight_kg - min_value).
-- ---------------------------------------------------------------------------
INSERT INTO tax_rules (rule_type, description, valid_from, valid_to)
VALUES ('MRB', 'MRB base quarterly rates 2024', DATE '2024-01-01', NULL);

-- Petrol (benzine)
INSERT INTO tax_brackets (rule_id, parameter_type, fuel_type, min_value, max_value, rate_per_unit, fixed_amount)
SELECT id, 'weight', 'petrol', 0,       500,   0.040000,   18.0000 FROM tax_rules WHERE description = 'MRB base quarterly rates 2024' UNION ALL
SELECT id, 'weight', 'petrol', 500,     1000,  0.055000,   38.0000 FROM tax_rules WHERE description = 'MRB base quarterly rates 2024' UNION ALL
SELECT id, 'weight', 'petrol', 1000,    1500,  0.080000,   65.5000 FROM tax_rules WHERE description = 'MRB base quarterly rates 2024' UNION ALL
SELECT id, 'weight', 'petrol', 1500,    2000,  0.100000,  105.5000 FROM tax_rules WHERE description = 'MRB base quarterly rates 2024' UNION ALL
SELECT id, 'weight', 'petrol', 2000,    NULL,  0.110000,  155.5000 FROM tax_rules WHERE description = 'MRB base quarterly rates 2024';

-- Diesel (~3.15x petrol as per Belastingdienst diesel surcharge)
INSERT INTO tax_brackets (rule_id, parameter_type, fuel_type, min_value, max_value, rate_per_unit, fixed_amount)
SELECT id, 'weight', 'diesel', 0,       500,   0.126000,   56.7000 FROM tax_rules WHERE description = 'MRB base quarterly rates 2024' UNION ALL
SELECT id, 'weight', 'diesel', 500,     1000,  0.173250,  119.7000 FROM tax_rules WHERE description = 'MRB base quarterly rates 2024' UNION ALL
SELECT id, 'weight', 'diesel', 1000,    1500,  0.252000,  206.3250 FROM tax_rules WHERE description = 'MRB base quarterly rates 2024' UNION ALL
SELECT id, 'weight', 'diesel', 1500,    2000,  0.315000,  332.3250 FROM tax_rules WHERE description = 'MRB base quarterly rates 2024' UNION ALL
SELECT id, 'weight', 'diesel', 2000,    NULL,  0.346500,  489.8250 FROM tax_rules WHERE description = 'MRB base quarterly rates 2024';

-- Electric (exempt in 2024 — all zero)
INSERT INTO tax_brackets (rule_id, parameter_type, fuel_type, min_value, max_value, rate_per_unit, fixed_amount)
SELECT id, 'weight', 'electric', 0, NULL, 0, 0 FROM tax_rules WHERE description = 'MRB base quarterly rates 2024';

-- ---------------------------------------------------------------------------
-- BPM — one-time registration tax on CO2 emissions (g/km).
-- Piecewise-linear cumulative function: bpm(co2) = fixed_amount + rate_per_unit * (co2 - min_value).
-- Electric: 0 across the board (exempt).
-- Diesel: same petrol curve + separate diesel surcharge rule below.
-- ---------------------------------------------------------------------------
INSERT INTO tax_rules (rule_type, description, valid_from, valid_to)
VALUES ('BPM', 'BPM CO2 brackets 2024', DATE '2024-01-01', NULL);

-- Petrol / general CO2 curve
INSERT INTO tax_brackets (rule_id, parameter_type, fuel_type, min_value, max_value, rate_per_unit, fixed_amount)
SELECT id, 'co2', 'petrol', 0,   79,   2.000000,       0.0000 FROM tax_rules WHERE description = 'BPM CO2 brackets 2024' UNION ALL
SELECT id, 'co2', 'petrol', 79,  102,  66.100000,    158.0000 FROM tax_rules WHERE description = 'BPM CO2 brackets 2024' UNION ALL
SELECT id, 'co2', 'petrol', 102, 143,  148.050000,  1678.3000 FROM tax_rules WHERE description = 'BPM CO2 brackets 2024' UNION ALL
SELECT id, 'co2', 'petrol', 143, 158,  240.550000,  7748.3500 FROM tax_rules WHERE description = 'BPM CO2 brackets 2024' UNION ALL
SELECT id, 'co2', 'petrol', 158, NULL, 481.700000, 11356.6000 FROM tax_rules WHERE description = 'BPM CO2 brackets 2024';

-- Diesel uses the same CO2 curve
INSERT INTO tax_brackets (rule_id, parameter_type, fuel_type, min_value, max_value, rate_per_unit, fixed_amount)
SELECT id, 'co2', 'diesel', 0,   79,   2.000000,       0.0000 FROM tax_rules WHERE description = 'BPM CO2 brackets 2024' UNION ALL
SELECT id, 'co2', 'diesel', 79,  102,  66.100000,    158.0000 FROM tax_rules WHERE description = 'BPM CO2 brackets 2024' UNION ALL
SELECT id, 'co2', 'diesel', 102, 143,  148.050000,  1678.3000 FROM tax_rules WHERE description = 'BPM CO2 brackets 2024' UNION ALL
SELECT id, 'co2', 'diesel', 143, 158,  240.550000,  7748.3500 FROM tax_rules WHERE description = 'BPM CO2 brackets 2024' UNION ALL
SELECT id, 'co2', 'diesel', 158, NULL, 481.700000, 11356.6000 FROM tax_rules WHERE description = 'BPM CO2 brackets 2024';

-- Electric exempt
INSERT INTO tax_brackets (rule_id, parameter_type, fuel_type, min_value, max_value, rate_per_unit, fixed_amount)
SELECT id, 'co2', 'electric', 0, NULL, 0, 0 FROM tax_rules WHERE description = 'BPM CO2 brackets 2024';

-- Diesel surcharge: flat part (below threshold) + per-g/km over threshold.
-- We model the diesel surcharge as a second BPM rule with fuel_type=diesel.
-- The calculator sums all matching BPM brackets for the vehicle's CO2.
INSERT INTO tax_rules (rule_type, description, valid_from, valid_to)
VALUES ('BPM', 'BPM diesel surcharge 2024', DATE '2024-01-01', NULL);

INSERT INTO tax_brackets (rule_id, parameter_type, fuel_type, min_value, max_value, rate_per_unit, fixed_amount)
SELECT id, 'co2', 'diesel', 0,  70,   0.000000,    0.0000 FROM tax_rules WHERE description = 'BPM diesel surcharge 2024' UNION ALL
SELECT id, 'co2', 'diesel', 70, NULL, 104.590000,  0.0000 FROM tax_rules WHERE description = 'BPM diesel surcharge 2024';
