import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ExpirationParams, ExpirationResponse } from '../types/expiration';

@Service()
export class ExpirationsService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  list(params: ExpirationParams): Observable<ExpirationResponse> {
    let httpParams = new HttpParams()
      .set('type', params.type)
      .set('page', params.page ?? 0)
      .set('size', params.size ?? 20);

    if (params.q) {
      httpParams = httpParams.set('q', params.q);
    }
    if (params.status) {
      httpParams = httpParams.set('status', params.status);
    }

    return this.http.get<ExpirationResponse>(`${this.apiUrl}/occupational-records/expirations`, {
      params: httpParams,
    });
  }
}
