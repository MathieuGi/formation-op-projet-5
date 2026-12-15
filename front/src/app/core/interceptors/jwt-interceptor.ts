import { HttpErrorResponse, HttpEvent, HttpHandlerFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { ErrorResponse } from '@core/models/responses/error-response.interface';
import { Session } from '@core/services/session';
import { catchError, Observable, throwError } from 'rxjs';

function isErrorResponse(error: unknown): error is ErrorResponse {
  return (
    typeof error === 'object' && error !== null && 'code' in error && typeof error.code === 'string'
  );
}

export function jwtInterceptor(
  request: HttpRequest<unknown>,
  next: HttpHandlerFn,
): Observable<HttpEvent<unknown>> {
  const sessionService = inject(Session);
  const router = inject(Router);

  if (sessionService.isLogged) {
    request = request.clone({
      setHeaders: {
        Authorization: `Bearer ${sessionService.token}`,
      },
    });
  }

  return next(request).pipe(
    catchError((error: unknown) => {
      const apiError: ErrorResponse | null =
        error instanceof HttpErrorResponse && isErrorResponse(error.error) ? error.error : null;

      if (apiError?.code === 'INVALID_TOKEN' && sessionService.isLogged) {
        sessionService.logout();

        router.navigateByUrl('/', { replaceUrl: true });
      }
      return throwError(() => error);
    }),
  );
}
