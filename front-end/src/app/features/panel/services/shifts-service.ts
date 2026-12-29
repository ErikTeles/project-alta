import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ShiftRequest, ShiftResponse } from '../types/shift';

@Service()
export class ShiftsService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  list(active?: boolean): Observable<ShiftResponse[]> {
    let params = new HttpParams();
    if (active !== undefined) {
      params = params.set('active', String(active));
    }

    return this.http.get<ShiftResponse[]>(`${this.apiUrl}/shifts`, { params });
  }

  create(payload: ShiftRequest): Observable<ShiftResponse> {
    return this.http.post<ShiftResponse>(`${this.apiUrl}/shifts`, payload);
  }

  update(id: string, payload: ShiftRequest): Observable<ShiftResponse> {
    return this.http.put<ShiftResponse>(`${this.apiUrl}/shifts/${id}`, payload);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/shifts/${id}`);
  }
}
