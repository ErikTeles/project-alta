import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { RecordTypeOption } from '../types/record-type-option';
import { TrainingCreateRequest } from '../types/training-create-request';
import { TrainingResponse } from '../types/training';

@Service()
export class TrainingsService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  list(active?: boolean): Observable<TrainingResponse[]> {
    let params = new HttpParams();
    if (active !== undefined) {
      params = params.set('active', String(active));
    }

    return this.http.get<TrainingResponse[]>(`${this.apiUrl}/trainings`, { params });
  }

  create(payload: TrainingCreateRequest): Observable<TrainingResponse> {
    return this.http.post<TrainingResponse>(`${this.apiUrl}/trainings`, payload);
  }

  recordTypes(): Observable<RecordTypeOption[]> {
    return this.http.get<RecordTypeOption[]>(`${this.apiUrl}/record-types`);
  }
}
