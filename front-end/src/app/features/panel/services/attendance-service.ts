import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { AttendanceSummary } from '../types/attendance-summary';

@Service()
export class AttendanceService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  summary(from: string, to: string): Observable<AttendanceSummary> {
    const params = new HttpParams().set('from', from).set('to', to);
    return this.http.get<AttendanceSummary>(`${this.apiUrl}/attendance/summary`, { params });
  }
}
