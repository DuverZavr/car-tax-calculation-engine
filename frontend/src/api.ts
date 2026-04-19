import type {
  ApiError,
  CalculateRequest,
  CalculateResponse,
  Metadata,
} from "./types";

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? "/api";

async function handle<T>(resp: Response): Promise<T> {
  if (resp.ok) return resp.json() as Promise<T>;
  let body: ApiError | undefined;
  try {
    body = (await resp.json()) as ApiError;
  } catch {
    /* ignore */
  }
  const msg = body?.message ?? `Request failed (${resp.status})`;
  throw new Error(msg);
}

export async function fetchMetadata(): Promise<Metadata> {
  const resp = await fetch(`${BASE_URL}/metadata`);
  return handle<Metadata>(resp);
}

export async function calculate(
  request: CalculateRequest
): Promise<CalculateResponse> {
  const resp = await fetch(`${BASE_URL}/calculate`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(request),
  });
  return handle<CalculateResponse>(resp);
}
