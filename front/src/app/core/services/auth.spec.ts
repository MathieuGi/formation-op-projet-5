import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Auth } from './auth';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';

describe('AuthService', () => {
  let service: Auth;
  let httpMock: HttpTestingController;

  const loginRequest = {
    identifier: 'userIdentifier',
    password: 'Azer12!!',
  };

  const registerRequest = {
    username: 'userIdentifier',
    email: 'email@test.fr',
    password: 'Azer12!!',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(Auth);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('register should POST the request body to /api/auth/register', () => {
    let completed = false;

    service.register(registerRequest).subscribe({
      complete: () => (completed = true),
    });

    const req = httpMock.expectOne('/api/auth/register');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(registerRequest);

    req.flush(null);

    expect(completed).toBe(true);
  });

  it('login should POST the request body to /api/auth/login', () => {
    let completed = false;

    service.login(loginRequest).subscribe({
      complete: () => (completed = true),
    });

    const req = httpMock.expectOne('/api/auth/login');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(loginRequest);

    req.flush(null);

    expect(completed).toBe(true);
  });
});
