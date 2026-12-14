import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot } from '@angular/router';
import { Session } from '@core/services/session';
import { authGuard } from './auth-guard';

describe('authGuard', () => {
  const sessionMock = { isLogged: false };
  const routerMock = { navigate: vi.fn() };
  const route = {} as ActivatedRouteSnapshot;
  const state = {} as RouterStateSnapshot;

  beforeEach(() => {
    sessionMock.isLogged = false;
    TestBed.configureTestingModule({
      providers: [
        { provide: Session, useValue: sessionMock },
        { provide: Router, useValue: routerMock },
      ],
    });
  });

  it('allows navigation when the user is logged in', () => {
    sessionMock.isLogged = true;

    const result = TestBed.runInInjectionContext(() => authGuard(route, state));

    expect(result).toBe(true);
    expect(routerMock.navigate).not.toHaveBeenCalled();
  });

  it('redirects to the landing page when the user is not logged in', () => {
    const result = TestBed.runInInjectionContext(() => authGuard(route, state));

    expect(result).toBe(false);
    expect(routerMock.navigate).toHaveBeenCalledWith(['']);
  });
});
