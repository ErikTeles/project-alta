import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { TrainingOption } from '../types/training-option';
import { InstructorSummary } from '../types/instructor-summary';
import { InstructorPageResponse } from '../types/instructor-list';
import { TrainingSessionCreateRequest, TrainingSessionSummary } from '../types/training-session';

@Service()
export class TrainingSessionsService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  listByPeriod(start: string, end: string): Observable<TrainingSessionSummary[]> {
    const params = new HttpParams().set('start', start).set('end', end);
    return this.http.get<TrainingSessionSummary[]>(`${this.apiUrl}/training-sessions`, { params });
  }

  findById(id: string): Observable<TrainingSessionSummary> {
    return this.http.get<TrainingSessionSummary>(`${this.apiUrl}/training-sessions/${id}`);
  }

  create(payload: TrainingSessionCreateRequest): Observable<TrainingSessionSummary> {
    return this.http.post<TrainingSessionSummary>(`${this.apiUrl}/training-sessions`, payload);
  }

  updateAttendance(
    id: string,
    employeeId: string,
    present: boolean,
  ): Observable<TrainingSessionSummary> {
    return this.http.put<TrainingSessionSummary>(
      `${this.apiUrl}/training-sessions/${id}/participants/${employeeId}/attendance`,
      { present },
    );
  }

  close(id: string): Observable<TrainingSessionSummary> {
    return this.http.post<TrainingSessionSummary>(
      `${this.apiUrl}/training-sessions/${id}/close`,
      {},
    );
  }

  updateParticipants(id: string, employeeIds: string[]): Observable<TrainingSessionSummary> {
    return this.http.put<TrainingSessionSummary>(
      `${this.apiUrl}/training-sessions/${id}/employees`,
      { employeeIds },
    );
  }

  trainings(): Observable<TrainingOption[]> {
    return this.http.get<TrainingOption[]>(`${this.apiUrl}/trainings`, {
      params: new HttpParams().set('active', 'true'),
    });
  }

  instructors(): Observable<InstructorSummary[]> {
    return this.http
      .get<InstructorPageResponse>(`${this.apiUrl}/instructors`, {
        params: new HttpParams().set('page', 0).set('size', 100).set('sort', 'name,asc'),
      })
      .pipe(map((page) => page.content));
  }
}
