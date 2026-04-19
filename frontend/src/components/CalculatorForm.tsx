import { useState, type FormEvent } from "react";
import type {
  CalculateRequest,
  FuelType,
  Metadata,
} from "../types";

interface Props {
  metadata: Metadata;
  onSubmit: (request: CalculateRequest) => void;
  loading: boolean;
}

const FUEL_LABELS: Record<FuelType, string> = {
  petrol: "Petrol",
  diesel: "Diesel",
  electric: "Electric",
};

export default function CalculatorForm({ metadata, onSubmit, loading }: Props) {
  const [weight, setWeight] = useState("1200");
  const [fuelType, setFuelType] = useState<FuelType>("petrol");
  const [co2, setCo2] = useState("120");
  const [province, setProvince] = useState(metadata.provinces[0] ?? "");

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    onSubmit({
      weight_kg: Number(weight),
      fuel_type: fuelType,
      co2_emissions: Number(co2),
      province,
    });
  }

  const co2Disabled = fuelType === "electric";

  return (
    <form className="form" onSubmit={handleSubmit}>
      <label className="field">
        <span>Weight (kg)</span>
        <input
          type="number"
          min={0}
          max={10000}
          step={1}
          value={weight}
          onChange={(e) => setWeight(e.target.value)}
          required
        />
      </label>

      <label className="field">
        <span>Fuel type</span>
        <select
          value={fuelType}
          onChange={(e) => setFuelType(e.target.value as FuelType)}
        >
          {metadata.fuel_types.map((f) => (
            <option key={f} value={f}>
              {FUEL_LABELS[f] ?? f}
            </option>
          ))}
        </select>
      </label>

      <label className="field">
        <span>CO₂ emissions (g/km)</span>
        <input
          type="number"
          min={0}
          max={1000}
          step={1}
          value={co2Disabled ? 0 : co2}
          onChange={(e) => setCo2(e.target.value)}
          disabled={co2Disabled}
          required
        />
      </label>

      <label className="field">
        <span>Province</span>
        <select value={province} onChange={(e) => setProvince(e.target.value)}>
          {metadata.provinces.map((p) => (
            <option key={p} value={p}>
              {p}
            </option>
          ))}
        </select>
      </label>

      <button className="btn" type="submit" disabled={loading}>
        {loading ? "Calculating…" : "Calculate"}
      </button>
    </form>
  );
}
