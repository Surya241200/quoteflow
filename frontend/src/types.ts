export type QuoteStatus = 'DRAFT' | 'SENT' | 'APPROVED' | 'REJECTED' | 'EXPIRED';

export interface QuoteItem {
  id: number;
  description: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
}

export interface Quote {
  id: number;
  customerName: string;
  customerEmail: string | null;
  status: QuoteStatus;
  items: QuoteItem[];
  total: number;
  createdAt: string;
  updatedAt: string;
}

export interface QuoteItemInput {
  description: string;
  quantity: number;
  unitPrice: number;
}

export interface CreateQuoteInput {
  customerName: string;
  customerEmail?: string;
  items: QuoteItemInput[];
}

/** Mirrors the backend workflow so the UI only offers legal moves. */
export const ALLOWED_TRANSITIONS: Record<QuoteStatus, QuoteStatus[]> = {
  DRAFT: ['SENT', 'EXPIRED'],
  SENT: ['APPROVED', 'REJECTED', 'EXPIRED'],
  APPROVED: [],
  REJECTED: [],
  EXPIRED: [],
};

export const ALL_STATUSES: QuoteStatus[] = ['DRAFT', 'SENT', 'APPROVED', 'REJECTED', 'EXPIRED'];
