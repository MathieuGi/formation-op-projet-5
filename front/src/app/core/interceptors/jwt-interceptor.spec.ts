import {
  HttpErrorResponse,
  HttpHandlerFn,
  HttpRequest,
  HttpResponse,
} from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { Session } from '@core/services/session';
import { firstValueFrom, of, throwError } from 'rxjs';
import { jwtInterceptor } from './jwt-interceptor';

describe('jwtInterceptor', () => {
  const sessionMock = {
    isLogged: false,
    token: null as string | null,
    logout: vi.fn(),
  };
  const routerMock = {
    navigateByUrl: vi.fn(),
  };
  const request = new HttpRequest('GET', '/api/posts');

  beforeEach(() => {
    sessionMock.isLogged = false;
    sessionMock.token = null;

    TestBed.configureTestingModule({
      providers: [
        { provide: Session, useValue: sessionMock },
        { provide: Router, useValue: routerMock },
      ],
    });
  });

  it('adds the bearer token when the user is logged in', async () => {
    sessionMock.isLogged = true;
    sessionMock.token = 'valid-token';
    const next = vi.fn((modifiedRequest: HttpRequest<unknown>) => {
      expect(modifiedRequest.headers.get('Authorization')).toBe('Bearer valid-token');
      return of(new HttpResponse({ status: 200 }));
    }) as HttpHandlerFn;

    await TestBed.runInInjectionContext(() => firstValueFrom(jwtInterceptor(request, next)));

    expect(next).toHaveBeenCalledOnce();
  });

  it('does not add an authorization header when the user is logged out', async () => {
    const next = vi.fn((modifiedRequest: HttpRequest<unknown>) => {
      expect(modifiedRequest.headers.has('Authorization')).toBe(false);
      return of(new HttpResponse({ status: 200 }));
    }) as HttpHandlerFn;

    await TestBed.runInInjectionContext(() => firstValueFrom(jwtInterceptor(request, next)));

    expect(next).toHaveBeenCalledOnce();
  });

  it('logs out and redirects when the token is invalid', async () => {
    sessionMock.isLogged = true;
    sessionMock.token = 'invalid-token';
    const error = new HttpErrorResponse({
      status: 401,
      error: {
        code: 'INVALID_TOKEN',
        message: 'The token is invalid',
      },
    });
    const next = vi.fn(() => throwError(() => error)) as HttpHandlerFn;

    await expect(
      TestBed.runInInjectionContext(() => firstValueFrom(jwtInterceptor(request, next))),
    ).rejects.toBe(error);

    expect(sessionMock.logout).toHaveBeenCalledOnce();
    expect(routerMock.navigateByUrl).toHaveBeenCalledWith('/', {
      replaceUrl: true,
    });
  });

  it('does not log out for another unauthorized error', async () => {
    sessionMock.isLogged = true;
    sessionMock.token = 'valid-token';
    const error = new HttpErrorResponse({
      status: 401,
      error: {
        code: 'INVALID_CREDENTIALS',
        message: 'The credentials are invalid',
      },
    });
    const next = vi.fn(() => throwError(() => error)) as HttpHandlerFn;

    await expect(
      TestBed.runInInjectionContext(() => firstValueFrom(jwtInterceptor(request, next))),
    ).rejects.toBe(error);

    expect(sessionMock.logout).not.toHaveBeenCalled();
    expect(routerMock.navigateByUrl).not.toHaveBeenCalled();
  });
});
