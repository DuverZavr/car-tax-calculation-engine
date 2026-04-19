import type { CalculateResponse } from "../types";

interface Props {
  result: CalculateResponse;
}

function formatEur(amount: string, currency: string) {
  const value = Number(amount);
  return new Intl.NumberFormat("en-NL", {
    style: "currency",
    currency,
    maximumFractionDigits: 2,
  }).format(value);
}

export default function ResultCard({ result }: Props) {
  return (
    <div className="result">
      <div className="result__hero">
        <span className="result__hero-label">Total first year</span>
        <span className="result__hero-value">
          {formatEur(result.total_first_year, result.currency)}
        </span>
      </div>

      <dl className="result__grid">
        <div>
          <dt>MRB (annual road tax)</dt>
          <dd>{formatEur(result.mrb_yearly, result.currency)}</dd>
        </div>
        <div>
          <dt>BPM (one-time registration)</dt>
          <dd>{formatEur(result.bpm_one_time, result.currency)}</dd>
        </div>
        <div>
          <dt>MRB annual base</dt>
          <dd>{formatEur(result.mrb_yearly_base, result.currency)}</dd>
        </div>
        <div>
          <dt>Opcenten</dt>
          <dd>{Number(result.opcenten_percentage).toFixed(2)}%</dd>
        </div>
        <div>
          <dt>Reference date</dt>
          <dd>{result.reference_date}</dd>
        </div>
      </dl>
    </div>
  );
}
