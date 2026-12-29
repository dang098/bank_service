import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth-service';
import { catchError, switchMap, throwError } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);

  const isAuthPublicEndpoint = req.url.includes('/auth/login') || req.url.includes('/auth/refresh');
  const isLogoutEndpoint = req.url.includes('/auth/logout');
  const token = authService.token();

  const authReq =
    !isAuthPublicEndpoint && token
      ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
      : req;

  return next(authReq).pipe(
    catchError((err: unknown) => {
      if (
        !(err instanceof HttpErrorResponse) ||
        err.status !== 401 ||
        isAuthPublicEndpoint ||
        isLogoutEndpoint ||
        !authService.token()
      ) {
        return throwError(() => err);
      }

      return authService.refreshToken().pipe(
        switchMap((res) => {
          const retryReq = req.clone({
            setHeaders: { Authorization: `Bearer ${res.token}` },
          });
          return next(retryReq);
        }),
        catchError((refreshErr: unknown) => {
          authService.clearSession();
          return throwError(() => refreshErr);
        }),
      );
    }),
  );
};
