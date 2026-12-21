import { useCallback, useEffect, useMemo, useState } from 'react';
import { createQuote, listQuotes, updateQuoteStatus } from './api';
import { ALLOWED_TRANSITIONS, ALL_STATUSES } from './types';
import type { Quote, QuoteItemInput, QuoteStatus } from './types';

const money = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
});

interface DraftItem {
  description: string;
  quantity: string;
  unitPrice: string;
}

const emptyItem = (): DraftItem => ({ description: '', quantity: '1', unitPrice: '' });

export default function App() {
  const [quotes, setQuotes] = useState<Quote[]>([]);
  const [filter, setFilter] = useState<QuoteStatus | 'ALL'>('ALL');
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const [customerName, setCustomerName] = useState('');
  const [customerEmail, setCustomerEmail] = useState('');
  const [items, setItems] = useState<DraftItem[]>([emptyItem()]);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await listQuotes(filter === 'ALL' ? undefined : filter);
      setQuotes(data);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed to load quotes');
    } finally {
      setLoading(false);
    }
  }, [filter]);

  useEffect(() => {
    void load();
  }, [load]);

  const selected = useMemo(
    () => quotes.find((q) => q.id === selectedId) ?? null,
    [quotes, selectedId],
  );

  const draftTotal = useMemo(
    () =>
      items.reduce((sum, item) => {
        const qty = Number(item.quantity) || 0;
        const price = Number(item.unitPrice) || 0;
        return sum + qty * price;
      }, 0),
    [items],
  );

  function updateItem(index: number, field: keyof DraftItem, value: string) {
    setItems((prev) => prev.map((item, i) => (i === index ? { ...item, [field]: value } : item)));
  }

  async function handleCreate(event: React.FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const payloadItems: QuoteItemInput[] = items.map((item) => ({
        description: item.description.trim(),
        quantity: Number(item.quantity),
        unitPrice: Number(item.unitPrice),
      }));
      const created = await createQuote({
        customerName: customerName.trim(),
        customerEmail: customerEmail.trim() || undefined,
        items: payloadItems,
      });
      setCustomerName('');
      setCustomerEmail('');
      setItems([emptyItem()]);
      setFilter('ALL');
      setSelectedId(created.id);
      await load();
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed to create quote');
    } finally {
      setBusy(false);
    }
  }

  async function handleTransition(quote: Quote, target: QuoteStatus) {
    setBusy(true);
    setError(null);
    try {
      const updated = await updateQuoteStatus(quote.id, target);
      setQuotes((prev) => prev.map((q) => (q.id === updated.id ? updated : q)));
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed to update status');
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="page">
      <header>
        <h1>QuoteFlow</h1>
        <p>Quote &amp; inquiry workflow — Spring Boot + React portfolio project</p>
      </header>

      {error && (
        <div className="banner banner-error" role="alert">
          {error}
          <button type="button" onClick={() => void load()}>
            Retry
          </button>
        </div>
      )}

      <main className="layout">
        <section className="card">
          <h2>New quote</h2>
          <form onSubmit={handleCreate}>
            <label>
              Customer name
              <input
                value={customerName}
                onChange={(e) => setCustomerName(e.target.value)}
                required
                placeholder="Acme Traders"
              />
            </label>
            <label>
              Customer email (optional)
              <input
                type="email"
                value={customerEmail}
                onChange={(e) => setCustomerEmail(e.target.value)}
                placeholder="buyer@acme.example"
              />
            </label>

            <h3>Line items</h3>
            {items.map((item, index) => (
              <div className="item-row" key={index}>
                <input
                  aria-label="Description"
                  value={item.description}
                  onChange={(e) => updateItem(index, 'description', e.target.value)}
                  required
                  placeholder="Description"
                />
                <input
                  aria-label="Quantity"
                  type="number"
                  min="1"
                  step="1"
                  value={item.quantity}
                  onChange={(e) => updateItem(index, 'quantity', e.target.value)}
                  required
                />
                <input
                  aria-label="Unit price"
                  type="number"
                  min="0"
                  step="0.01"
                  value={item.unitPrice}
                  onChange={(e) => updateItem(index, 'unitPrice', e.target.value)}
                  required
                  placeholder="Unit price"
                />
                <button
                  type="button"
                  className="ghost"
                  disabled={items.length === 1}
                  onClick={() => setItems((prev) => prev.filter((_, i) => i !== index))}
                >
                  Remove
                </button>
              </div>
            ))}
            <button type="button" className="ghost" onClick={() => setItems((prev) => [...prev, emptyItem()])}>
              + Add item
            </button>

            <div className="form-footer">
              <span>
                Total: <strong>{money.format(draftTotal)}</strong>
              </span>
              <button type="submit" disabled={busy}>
                {busy ? 'Saving…' : 'Create draft quote'}
              </button>
            </div>
          </form>
        </section>

        <section className="card">
          <div className="list-header">
            <h2>Quotes</h2>
            <select
              aria-label="Filter by status"
              value={filter}
              onChange={(e) => setFilter(e.target.value as QuoteStatus | 'ALL')}
            >
              <option value="ALL">All statuses</option>
              {ALL_STATUSES.map((status) => (
                <option key={status} value={status}>
                  {status}
                </option>
              ))}
            </select>
          </div>

          {loading ? (
            <p className="muted">Loading quotes…</p>
          ) : quotes.length === 0 ? (
            <p className="muted">No quotes yet. Create the first one on the left.</p>
          ) : (
            <ul className="quote-list">
              {quotes.map((quote) => (
                <li key={quote.id}>
                  <button
                    type="button"
                    className={quote.id === selectedId ? 'quote-row selected' : 'quote-row'}
                    onClick={() => setSelectedId(quote.id)}
                  >
                    <span>
                      <strong>#{quote.id}</strong> {quote.customerName}
                    </span>
                    <span className={`badge badge-${quote.status.toLowerCase()}`}>{quote.status}</span>
                    <span>{money.format(quote.total)}</span>
                  </button>
                </li>
              ))}
            </ul>
          )}

          {selected && (
            <div className="detail">
              <h3>
                Quote #{selected.id} — {selected.customerName}
              </h3>
              <p className="muted">
                {selected.customerEmail ?? 'No email'} · Created{' '}
                {new Date(selected.createdAt).toLocaleString()}
              </p>
              <table>
                <thead>
                  <tr>
                    <th>Description</th>
                    <th>Qty</th>
                    <th>Unit price</th>
                    <th>Line total</th>
                  </tr>
                </thead>
                <tbody>
                  {selected.items.map((item) => (
                    <tr key={item.id}>
                      <td>{item.description}</td>
                      <td>{item.quantity}</td>
                      <td>{money.format(item.unitPrice)}</td>
                      <td>{money.format(item.lineTotal)}</td>
                    </tr>
                  ))}
                </tbody>
                <tfoot>
                  <tr>
                    <td colSpan={3}>Total</td>
                    <td>{money.format(selected.total)}</td>
                  </tr>
                </tfoot>
              </table>

              <div className="actions">
                <span className={`badge badge-${selected.status.toLowerCase()}`}>{selected.status}</span>
                {ALLOWED_TRANSITIONS[selected.status].map((target) => (
                  <button
                    key={target}
                    type="button"
                    disabled={busy}
                    onClick={() => void handleTransition(selected, target)}
                  >
                    Move to {target}
                  </button>
                ))}
                {ALLOWED_TRANSITIONS[selected.status].length === 0 && (
                  <span className="muted">Terminal state — no further transitions.</span>
                )}
              </div>
            </div>
          )}
        </section>
      </main>
    </div>
  );
}
