# Car Tax Calculator (Netherlands)

A backend-focused financial calculation service that computes Dutch vehicle
ownership costs (**MRB** — annual road tax, **BPM** — one-time registration
tax) from key vehicle parameters: weight, fuel type, CO₂ emissions, and
province.

---

## Stack


| Layer    | Tech                                                       |
| -------- | ---------------------------------------------------------- |
| Backend  | Java 21, Spring Boot 3.3, Spring Data JPA, Bean Validation |
| Database | PostgreSQL 16 + Flyway migrations                          |
| Frontend | React 18 + TypeScript + Vite                               |


---

## Architecture

```
CalculateRequest
        │
        ▼
CalculationService ──► MrbCalculator ──► TaxRuleRepository    (rules + brackets)
                    └► BpmCalculator    ProvinceSurchargeRepository (opcenten)
                                │
                                ▼
                        BracketEvaluator  (piecewise-linear evaluation)
```

### Database model

```
tax_rules (id, rule_type ∈ {MRB, BPM}, valid_from, valid_to, description)
    │
    └─◇ tax_brackets (rule_id, parameter_type ∈ {weight, co2}, fuel_type,
                      min_value, max_value, rate_per_unit, fixed_amount)

province_surcharges (province, percentage, valid_from, valid_to)
```

Each bracket represents a single piecewise-linear segment:

```
amount(x) = fixed_amount + rate_per_unit × (x − min_value)   for min ≤ x < max
```

The total for a rule is the matching bracket's value. The total for a tax
(MRB / BPM) is the sum across all active rules for that tax type.

---

## Calculation model

### MRB (annual road tax)

```
quarterly_base  = Σ bracket(weight, fuel)   over active MRB rules
annual_base     = 4 × quarterly_base
annual_total    = annual_base × (1 + opcenten_pct / 100)
```

### BPM (one-time registration tax)

```
bpm_total = Σ bracket(co2, fuel)   over active BPM rules
```

Active BPM rules typically are: the base CO₂ curve + a diesel surcharge.
Electric vehicles map to zero-amount brackets (exempt in 2024).

### First-year total

```
total_first_year = mrb_yearly + bpm_one_time
```

All intermediate results are rounded to 4 decimals (storage scale), final
user-facing amounts to 2 decimals.

---

## API

All endpoints are under `/api`. Request/response bodies use `snake_case`.

### `POST /api/calculate`

```json
{
  "weight_kg": 1200,
  "fuel_type": "petrol",
  "co2_emissions": 120,
  "province": "Noord-Holland",
  "reference_date": "2024-06-01"
}
```

`reference_date` is optional and defaults to today (UTC).

**Response**

```json
{
  "mrb_yearly": 547.35,
  "mrb_quarterly_base": 81.50,
  "mrb_yearly_base": 326.00,
  "opcenten_percentage": 67.90,
  "bpm_one_time": 4343.20,
  "total_first_year": 4890.55,
  "reference_date": "2024-06-01",
  "currency": "EUR"
}
```

### `GET /api/metadata`

Returns the list of provinces and fuel types the backend currently knows
about — used to populate the frontend dropdowns.

### `GET /api/health`

Returns `ok`.

---

## Running locally

### 1. Start PostgreSQL

```bash
docker compose up -d
```

This starts Postgres on `localhost:5432` with database / user / password
`cartax` / `cartax` / `cartax`.

### 2. Run the backend

```bash
cd backend
./mvnw spring-boot:run         # Linux / macOS
mvnw.cmd spring-boot:run       # Windows
```

On first start Flyway applies `V1__init_schema.sql` and
`V2__seed_2024_rates.sql`. The API is then available on
`http://localhost:8080`.

### 3. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend runs on `http://localhost:5173` and proxies `/api` to the
backend.