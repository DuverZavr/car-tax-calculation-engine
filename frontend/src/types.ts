export type FuelType = "petrol" | "diesel" | "electric";

export interface CalculateRequest {
  weight_kg: number;
  fuel_type: FuelType;
  co2_emissions: number;
  province: string;
}

export interface CalculateResponse {
  mrb_yearly: string;
  mrb_quarterly_base: string;
  mrb_yearly_base: string;
  opcenten_percentage: string;
  bpm_one_time: string;
  total_first_year: string;
  reference_date: string;
  currency: string;
}

export interface Metadata {
  provinces: string[];
  fuel_types: FuelType[];
}

export interface ApiError {
  error: string;
  message: string;
  details?: Record<string, string>;
}
