import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface LoginRequest {
  email: string;
  password: string;
  rememberMe: boolean;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  // A API responde 204 e grava o cookie HTTP-only "access_token".
  login(request: LoginRequest): Observable<void> {
    return this.http.post<void>(environment.routes.login, request);
  }
}
