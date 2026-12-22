import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { DepartmentOption } from '../types/department-option';
import { EmployeeCreateRequest } from '../types/employee-create-request';
import { EmployeeListParams, EmployeeListSummary, EmployeePageResponse } from '../types/employee-list';

@Service()
export class EmployeesService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  list(params: EmployeeListParams): Observable<EmployeePageResponse> {
    let httpParams = new HttpParams()
      .set('page', params.page ?? 0)
      .set('size', params.size ?? 20)
      .set('sort', params.sort ?? 'name,asc');

    if (params.q) {
      httpParams = httpParams.set('q', params.q);
    }
    if (params.departmentId) {
      httpParams = httpParams.set('departmentId', params.departmentId);
    }
    if (params.active !== undefined) {
      httpParams = httpParams.set('active', String(params.active));
    }
    if (params.situation) {
      httpParams = httpParams.set('situation', params.situation);
    }

    return this.http.get<EmployeePageResponse>(`${this.apiUrl}/employees`, {
      params: httpParams,
    });
  }

  summary(): Observable<EmployeeListSummary> {
    return this.http.get<EmployeeListSummary>(`${this.apiUrl}/employees/summary`);
  }

  departments(): Observable<DepartmentOption[]> {
    return this.http.get<DepartmentOption[]>(`${this.apiUrl}/departments`);
  }

  create(payload: EmployeeCreateRequest): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/employees`, payload);
  }
}
