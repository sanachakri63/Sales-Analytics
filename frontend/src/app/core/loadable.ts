import { HttpErrorResponse } from '@angular/common/http';
import { Signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { Observable, catchError, debounceTime, map, of, startWith, switchMap } from 'rxjs';

/** The three things every widget must show: loading, an error, or the data. */
export interface Loadable<T> {
  loading: boolean;
  error: string | null;
  data: T | null;
}

const LOADING = { loading: true, error: null, data: null };

/**
 * Wraps a one-off HTTP call (e.g. GET /api/dashboard/kpis) into a signal that
 * starts as { loading: true } and becomes { data } or { error }.
 * Call it in a component field initializer.
 */
export function loadable<T>(source$: Observable<T>): Signal<Loadable<T>> {
  return toSignal(wrap(source$), { initialValue: LOADING as Loadable<T> });
}

/**
 * Re-runs an HTTP call every time `query` changes (filters, sorting, page).
 * switchMap cancels the previous request if the user changes a filter
 * before the answer arrives, so the table never shows stale results.
 */
export function loadableOnChange<Q, T>(
  query: Signal<Q>,
  request: (q: Q) => Observable<T>,
  debounceMs = 250,
): Signal<Loadable<T>> {
  const result$ = toObservable(query).pipe(
    debounceTime(debounceMs),
    switchMap((q) => wrap(request(q))),
  );
  return toSignal(result$, { initialValue: LOADING as Loadable<T> });
}

function wrap<T>(source$: Observable<T>): Observable<Loadable<T>> {
  return source$.pipe(
    map((data) => ({ loading: false, error: null, data })),
    startWith(LOADING as Loadable<T>),
    catchError((err) => of({ loading: false, error: errorMessage(err), data: null })),
  );
}

/** Converts an HTTP error into a sentence a user can act on. */
export function errorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'Cannot reach the backend at http://localhost:8080. Is Spring Boot running?';
    }
    const apiMessage = err.error?.message;
    return apiMessage ? `${apiMessage} (HTTP ${err.status})` : `Request failed (HTTP ${err.status})`;
  }
  return 'Something went wrong.';
}
