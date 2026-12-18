import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { Auth } from '@feature/auth/services/auth';
import { Session } from '@core/services/session';
import { LoginRequest } from '@core/models/requests/login-request.interface';
import { of, throwError } from 'rxjs';
import { Login } from './login';

describe('Login', () => {
  let component: Login;
  let fixture: ComponentFixture<Login>;
  const authServiceMock = { login: vi.fn() };
  const sessionMock = { login: vi.fn() };
  const routerMock = { navigate: vi.fn() };
  const valid: LoginRequest = {
    identifier: 'email@test.fr',
    password: 'Azer12!!',
  };

  beforeEach(async () => {
    authServiceMock.login.mockReturnValue(of({ token: 'token' }));

    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        { provide: Auth, useValue: authServiceMock },
        { provide: Session, useValue: sessionMock },
        { provide: Router, useValue: routerMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Login);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('submits the credentials and navigates after a successful login', () => {
    const request = { identifier: 'user@example.com', password: 'Password1!' };
    const event = new Event('submit');
    vi.spyOn(event, 'preventDefault');
    component.LoginModel.set(request);

    component.submit(event);

    expect(event.preventDefault).toHaveBeenCalled();
    expect(authServiceMock.login).toHaveBeenCalledWith(request);
    expect(sessionMock.login).toHaveBeenCalledWith('token');
    expect(routerMock.navigate).toHaveBeenCalledWith(['/posts']);
  });

  it('shows the translated message for invalid credentials', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    authServiceMock.login.mockReturnValue(
      throwError(() => ({
        error: { code: 'AUTHENTICATION_ERROR', message: 'Invalid credentials' },
      })),
    );

    component.submit(new Event('submit'));

    expect(component.error()).toBe('Identifiant ou mot de passe incorrecte');
  });

  describe('validation', () => {
    beforeEach(() => {
      component.LoginModel.set(valid);
    });

    it('accepts valid form', () => {
      expect(component.loginForm().valid()).toBe(true);
    });

    it.each(['identifier', 'password'] as const)(
      'has an invalid field when %s is empty',
      (field) => {
        component.LoginModel.update((model) => ({
          ...model,
          [field]: '',
        }));

        expect(component.loginForm[field]().invalid()).toBe(true);
      },
    );
  });

  describe('submit', () => {
    beforeEach(() => component.LoginModel.set(valid));

    it('should call authService.login with form values', () => {
      authServiceMock.login.mockReturnValue(of(undefined));
      component.submit(new Event('submit'));
      expect(authServiceMock.login).toHaveBeenCalledWith(valid);
    });

    it('should navigate to "/posts" and store token in sessionService if success', () => {
      authServiceMock.login.mockReturnValue(of({ token: 'token' }));
      component.submit(new Event('submit'));
      expect(sessionMock.login).toHaveBeenCalledWith('token');
      expect(routerMock.navigate).toHaveBeenCalledWith(['/posts']);
      expect(component.error()).toBe('');
    });

    it('should stay on the page and has error if login() fails', () => {
      authServiceMock.login.mockReturnValue(throwError(() => new Error('x')));
      component.submit(new Event('submit'));
      expect(component.error()).toBeTruthy();
      expect(routerMock.navigate).not.toHaveBeenCalled();
    });
  });

  describe('template', () => {
    it('should disabled the submit button if form is invalid', () => {
      const btn = fixture.nativeElement.querySelector('button[type=submit]');
      expect(btn.disabled).toBe(true);
      component.LoginModel.set(valid);
      fixture.detectChanges();
      expect(btn.disabled).toBe(false);
    });

    it('should display error message when invalid form', () => {
      expect(fixture.nativeElement.querySelector('[data-testid="error-msg"]')).toBeNull();
      component.error.update(() => 'Error');
      fixture.detectChanges();
      expect(fixture.nativeElement.querySelector('[data-testid="error-msg"]')).not.toBeNull();
    });
  });
});

describe('Login integration', () => {
  let component: Login;
  let http: HttpTestingController;
  let router: Router;
  let session: Session;
  let harness: RouterTestingHarness;
  const valid: LoginRequest = {
    identifier: 'email@test.fr',
    password: 'Azer12!!',
  };

  beforeEach(async () => {
    localStorage.removeItem('token');

    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([
          { path: 'auth/login', component: Login },
          { path: 'posts', children: [] },
        ]),
      ],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    session = TestBed.inject(Session);
    harness = await RouterTestingHarness.create('/auth/login');
    component = harness.routeDebugElement?.componentInstance as Login;
  });

  afterEach(() => {
    http.verify();
    localStorage.removeItem('token');
    vi.restoreAllMocks();
  });

  it('sends the form data and navigates to /posts after success', async () => {
    component.LoginModel.set(valid);
    component.submit(new Event('submit'));

    const request = http.expectOne({
      method: 'POST',
      url: '/api/auth/login',
    });

    expect(request.request.body).toEqual(valid);

    request.flush({ token: 'token' });
    await harness.fixture.whenStable();

    expect(session.isLogged).toBe(true);
    expect(session.token).toBe('token');
    expect(router.url).toBe('/posts');
  });

  it('stays on the page and displays the translated message when login fails', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    component.LoginModel.set(valid);
    component.submit(new Event('submit'));

    const request = http.expectOne({
      method: 'POST',
      url: '/api/auth/login',
    });

    request.flush(
      {
        code: 'AUTHENTICATION_ERROR',
        message: 'Invalid credentials',
      },
      { status: 401, statusText: 'Unauthorized' },
    );

    expect(session.isLogged).toBe(false);
    expect(router.url).toBe('/auth/login');
    expect(component.error()).toBe('Identifiant ou mot de passe incorrecte');
  });
});
