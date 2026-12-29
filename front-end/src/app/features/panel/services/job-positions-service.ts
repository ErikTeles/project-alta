import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  JobPositionOption,
  JobPositionRequest,
} from '../types/job-position-option';

@Service()
export class JobPositionsService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  list(): Observable<JobPositionOption[]> {
    return this.http.get<JobPositionOption[]>(`${this.apiUrl}/job-positions`);
  }

  create(payload: JobPositionRequest): Observable<JobPositionOption> {
    return this.http.post<JobPositionOption>(`${this.apiUrl}/job-positions`, payload);
  }

  update(id: string, payload: JobPositionRequest): Observable<JobPositionOption> {
    return this.http.put<JobPositionOption>(`${this.apiUrl}/job-positions/${id}`, payload);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/job-positions/${id}`);
  }
}
