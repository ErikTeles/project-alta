import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { DepartmentOption, DepartmentRequest } from '../types/department-option';

@Service()
export class DepartmentsService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  list(): Observable<DepartmentOption[]> {
    return this.http.get<DepartmentOption[]>(`${this.apiUrl}/departments`);
  }

  create(payload: DepartmentRequest): Observable<DepartmentOption> {
    return this.http.post<DepartmentOption>(`${this.apiUrl}/departments`, payload);
  }

  update(id: string, payload: DepartmentRequest): Observable<DepartmentOption> {
    return this.http.put<DepartmentOption>(`${this.apiUrl}/departments/${id}`, payload);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/departments/${id}`);
  }
}
