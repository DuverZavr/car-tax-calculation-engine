import { useEffect, useState } from "react";
import { calculate, fetchMetadata } from "./api";
import CalculatorForm from "./components/CalculatorForm";
import ResultCard from "./components/ResultCard";
import type {
  CalculateRequest,
  CalculateResponse,
  Metadata,
} from "./types";

export default function App() {
  const [metadata, setMetadata] = useState<Metadata | null>(null);
  const [metaError, setMetaError] = useState<string | null>(null);
  const [result, setResult] = useState<CalculateResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetchMetadata()
      .then(setMetadata)
      .catch((e: Error) => setMetaError(e.message));
  }, []);

  async function handleSubmit(request: CalculateRequest) {
    setLoading(true);
    setError(null);
    try {
      const response = await calculate(request);
      setResult(response);
    } catch (e) {
      setError((e as Error).message);
      setResult(null);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="page">
      <header className="page__header">
        <h1>Car Tax Calculator</h1>
        <p className="page__subtitle">
          Estimate Dutch vehicle ownership taxes (MRB + BPM).
        </p>
      </header>

      <main className="page__main">
        <section className="card">
          <h2>Vehicle</h2>
          {metaError && (
            <p className="notice notice--error">
              Could not load metadata: {metaError}
            </p>
          )}
          {metadata && (
            <CalculatorForm
              metadata={metadata}
              onSubmit={handleSubmit}
              loading={loading}
            />
          )}
        </section>

        <section className="card">
          <h2>Result</h2>
          {error && <p className="notice notice--error">{error}</p>}
          {!error && !result && (
            <p className="notice">Fill in the form to see your estimate.</p>
          )}
          {result && <ResultCard result={result} />}
        </section>
      </main>
    </div>
  );
}
