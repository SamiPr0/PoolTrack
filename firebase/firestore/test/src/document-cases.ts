import { readFileSync } from 'fs';

/** One document the rules and the app's decoders are checked against, see fixtures/document-cases.json. */
export interface DocumentCase {
  collection: 'entries' | 'subscriptions' | 'settings';
  name: string;
  id: string;
  valid: boolean;
  /** Set when the app still reads a document the rules refuse: data an earlier version stored. */
  readable?: boolean;
  data: Record<string, unknown>;
}

const fixture = JSON.parse(
  readFileSync(new URL('../fixtures/document-cases.json', import.meta.url), 'utf-8'),
);

/** Replaces every `{"$now": n}` by `now + n`. */
function resolve(value: unknown, now: number): unknown {
  if (value !== null && typeof value === 'object') {
    const object = value as Record<string, unknown>;
    if (typeof object['$now'] === 'number') return now + object['$now'];
  }
  return value;
}

/** The cases with their times resolved against [now] and their `auto` id derived. */
export function documentCases(now: number): DocumentCase[] {
  return fixture.cases.map((c: DocumentCase) => {
    const data = Object.fromEntries(
      Object.entries(c.data).map(([key, value]) => [key, resolve(value, now)]),
    );
    const id = c.id === 'auto' ? derivedId(c.collection, data) : c.id;
    return { ...c, data, id };
  });
}

/** The id a document of [collection] is stored under, derived from its fields. */
function derivedId(collection: string, data: Record<string, unknown>): string {
  if (collection === 'subscriptions') return String(data['id']);
  return `${data['timestampEpochMilli']}_${data['subscriptionId'] ?? 'none'}`;
}
