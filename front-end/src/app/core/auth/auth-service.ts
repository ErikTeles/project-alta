import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { LoginDTO } from './dtos/login-dto';

@Service()
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  // A API responde 204 e grava o cookie HTTP-only "access_token".
  login(request: LoginDTO): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/auth/login`, request);
  }

  isAuthenticated(): boolean {
    return true;
  }
}
