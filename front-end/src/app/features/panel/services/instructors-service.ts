import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { InstructorCreateRequest } from '../types/instructor-create-request';
import { InstructorListParams, InstructorPageResponse } from '../types/instructor-list';

@Service()
export class InstructorsService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  list(params: InstructorListParams): Observable<InstructorPageResponse> {
    let httpParams = new HttpParams()
      .set('page', params.page ?? 0)
      .set('size', params.size ?? 20)
      .set('sort', params.sort ?? 'name,asc');

    if (params.q) {
      httpParams = httpParams.set('q', params.q);
    }

    return this.http.get<InstructorPageResponse>(`${this.apiUrl}/instructors`, {
      params: httpParams,
    });
  }

  create(payload: InstructorCreateRequest): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/instructors`, payload);
  }
}
