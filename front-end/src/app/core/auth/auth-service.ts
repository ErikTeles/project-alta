import { HttpClient } from '@angular/common/http';
import { computed, inject, Service, signal } from '@angular/core';
import { firstValueFrom, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthUser } from './types/auth-user';
import { Credentials } from './types/credentials';

@Service()
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  private _authenticatedUser = signal<AuthUser | null>(null);
  readonly authenticatedUser = this._authenticatedUser.asReadonly();
  readonly isAuthenticated = computed(() => this._authenticatedUser() !== null);

  async loadSession(): Promise<void> {
    try {
      const user = await firstValueFrom(this.http.get<AuthUser | null>(`${this.apiUrl}/auth/me`));
      this._authenticatedUser.set(user);
    } catch {
      this._authenticatedUser.set(null);
    }
  }

  login(credentials: Credentials) {
    return this.http
      .post<AuthUser>(`${this.apiUrl}/auth/login`, credentials)
      .pipe(tap((user) => this._authenticatedUser.set(user)));
  }

  logout() {
    return this.http
      .post(`${this.apiUrl}/auth/logout`, {})
      .pipe(tap(() => this._authenticatedUser.set(null)));
  }

  clear() {
    this._authenticatedUser.set(null);
  }
}
