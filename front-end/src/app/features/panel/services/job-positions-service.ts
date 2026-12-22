import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { JobPositionOption } from '../types/job-position-option';

@Service()
export class JobPositionsService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  list(): Observable<JobPositionOption[]> {
    return this.http.get<JobPositionOption[]>(`${this.apiUrl}/job-positions`);
  }
}
