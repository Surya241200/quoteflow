import type { CreateQuoteInput, Quote, QuoteStatus } from './types';

const API_BASE = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

interface ProblemDetail {
  title?: string;
  detail?: string;
  fieldErrors?: Record<string, string>;
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      headers: { 'Content-Type': 'application/json' },
      ...init,
    });
  } catch {
    throw new Error(`Cannot reach the QuoteFlow API at ${API_BASE}. Is the backend running?`);
  }

  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const problem = (await response.json()) as ProblemDetail;
      if (problem.fieldErrors) {
        message = Object.values(problem.fieldErrors).join('; ');
      } else if (problem.detail) {
        message = problem.detail;
      }
    } catch {
      // Non-JSON error body; keep the generic message.
    }
    throw new Error(message);
  }

  return (await response.json()) as T;
}

export function listQuotes(status?: QuoteStatus): Promise<Quote[]> {
  const query = status ? `?status=${status}` : '';
  return request<Quote[]>(`/api/quotes${query}`);
}

export function createQuote(input: CreateQuoteInput): Promise<Quote> {
  return request<Quote>('/api/quotes', {
    method: 'POST',
    body: JSON.stringify(input),
  });
}

export function updateQuoteStatus(id: number, status: QuoteStatus): Promise<Quote> {
  return request<Quote>(`/api/quotes/${id}/status`, {
    method: 'PATCH',
    body: JSON.stringify({ status }),
  });
}
