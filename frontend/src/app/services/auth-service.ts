import { computed, inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { map, Observable, tap, throwError } from 'rxjs';
import { ApiResponse } from '../models/api-model';

export const API_URL = 'http://localhost:8080/api';
const TOKEN_KEY = 'access_token';
export interface AuthenticationResponse {
  token: string;
  authenticated: boolean;
}
interface JwtPayload {
  sub: string;
  scope: string;
  exp: number;
}
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly _token = signal<string | null>(localStorage.getItem(TOKEN_KEY));
  readonly token = this._token.asReadonly();
  readonly payload = computed(() => this.decodeToken(this._token()));

  readonly userName = computed(() => this.payload()?.sub ?? null);
  readonly isAdmin = computed(() => {
    const scope = this.payload()?.scope ?? '';
    return scope.split(' ').includes('ROLE_ADMIN');
  });
  readonly isAuthenticated = computed(() => this._token() !== null);

  login(userName: string, password: string): Observable<AuthenticationResponse> {
    return this.http
      .post<ApiResponse<AuthenticationResponse>>(`${API_URL}/auth/login`, { userName, password })
      .pipe(
        map((res) => {
          if (!res.result) {
            throw new Error(res.message ?? 'Không nhận được dữ liệu từ server');
          }
          return res.result;
        }),
        tap((result) => this.saveToken(result.token)),
      );
  }

  refreshToken(): Observable<AuthenticationResponse> {
    const currentToken = this._token();
    if (!currentToken) {
      return throwError(() => new Error('Không có token'));
    }
    return this.http
      .post<ApiResponse<AuthenticationResponse>>(`${API_URL}/auth/refresh`, { token: currentToken })
      .pipe(
        map((res) => {
          if (!res.result) {
            throw new Error(res.message ?? 'Không nhận được dữ liệu từ server');
          }
          return res.result;
        }),
        tap((result) => this.saveToken(result.token)),
      );
  }

  clearSession(): void {
    localStorage.removeItem(TOKEN_KEY);
    this._token.set(null);
    void this.router.navigate(['/login']);
  }
  logout(): void {
    if (!this.token()) {
      this.clearSession();
      return;
    }
    this.http.post<ApiResponse<void>>(`${API_URL}/auth/logout`, {}).subscribe({
      next: () => this.clearSession(),
      error: () => this.clearSession(),
    });
  }

  private saveToken(token: string): void {
    localStorage.setItem(TOKEN_KEY, token);
    this._token.set(token);
  }

  private decodeToken(token: string | null): JwtPayload | null {
    if (!token) return null;
    try {
      const parts = token.split('.');
      if (parts.length !== 3) return null;
      const base64 = parts[1].replaceAll('-', '+').replaceAll('_', '/');
      const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
      return JSON.parse(atob(padded)) as JwtPayload;
    } catch {
      return null;
    }
  }
}
