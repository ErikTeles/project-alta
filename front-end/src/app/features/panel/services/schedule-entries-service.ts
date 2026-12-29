import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  ScheduleEntryCreateRequest,
  ScheduleEntryResponse,
  ScheduleEntryUpdateRequest,
} from '../types/schedule-entry';

export interface ScheduleEntryListParams {
  weekStart?: string;
  employeeId?: string;
}

@Service()
export class ScheduleEntriesService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  list(params: ScheduleEntryListParams = {}): Observable<ScheduleEntryResponse[]> {
    let httpParams = new HttpParams();
    if (params.weekStart) {
      httpParams = httpParams.set('weekStart', params.weekStart);
    }
    if (params.employeeId) {
      httpParams = httpParams.set('employeeId', params.employeeId);
    }

    return this.http.get<ScheduleEntryResponse[]>(`${this.apiUrl}/schedule-entries`, {
      params: httpParams,
    });
  }

  create(payload: ScheduleEntryCreateRequest): Observable<ScheduleEntryResponse> {
    return this.http.post<ScheduleEntryResponse>(`${this.apiUrl}/schedule-entries`, payload);
  }

  update(id: string, payload: ScheduleEntryUpdateRequest): Observable<ScheduleEntryResponse> {
    return this.http.put<ScheduleEntryResponse>(`${this.apiUrl}/schedule-entries/${id}`, payload);
  }

  publish(id: string): Observable<ScheduleEntryResponse> {
    return this.http.patch<ScheduleEntryResponse>(`${this.apiUrl}/schedule-entries/${id}/publish`, {});
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/schedule-entries/${id}`);
  }
}
