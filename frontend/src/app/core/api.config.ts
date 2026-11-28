import { HttpParams } from '@angular/common/http';

/** Where Spring Boot is running. Change this one line if you use another port. */
export const API_BASE_URL = 'http://localhost:8080/api';

/**
 * Turns { region: 'West', page: 0, customerName: '' } into ?region=West&page=0
 * Empty / undefined values are skipped so the backend treats them as "no filter".
 */
export function toHttpParams(values: object): HttpParams {
  let params = new HttpParams();
  for (const [key, value] of Object.entries(values)) {
    if (value === undefined || value === null || value === '') continue;
    params = params.set(key, String(value));
  }
  return params;
}
