import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Auth } from '@feature/auth/services/auth';
import { Session } from '@core/services/session';
import { of, throwError } from 'rxjs';
import { Register } from './register';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { RegisterRequest } from '@core/models/requests/register-request.interface';

describe('Register', () => {
  let component: Register;
  let fixture: ComponentFixture<Register>;
  const authMock = { register: vi.fn() };
  const sessionMock = { login: vi.fn() };
  const routerMock = { navigate: vi.fn() };

  const valid: RegisterRequest = {
    email: 'email@test.fr',
    username: 'username',
    password: 'Azer12!!',
  };

  beforeEach(async () => {
    authMock.register.mockReturnValue(of({ token: 'token' }));

    await TestBed.configureTestingModule({
      imports: [Register],
      providers: [
        { provide: Auth, useValue: authMock },
        { provide: Session, useValue: sessionMock },
        { provide: Router, useValue: routerMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Register);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('submits the registration details', () => {
    const request = {
      username: 'new-user',
      email: 'user@example.com',
      password: 'Password1!',
    };
    const event = new Event('submit');
    vi.spyOn(event, 'preventDefault');
    component.registerModel.set(request);

    component.submit(event);

    expect(event.preventDefault).toHaveBeenCalled();
    expect(authMock.register).toHaveBeenCalledWith(request);
    expect(sessionMock.login).toHaveBeenCalledWith('token');
    expect(routerMock.navigate).toHaveBeenCalledWith(['/posts']);
  });

  it('shows the translated message when the email already exists', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    authMock.register.mockReturnValue(
      throwError(() => ({
        error: { code: 'EMAIL_EXISTS', message: 'Account already exists' },
      })),
    );

    component.submit(new Event('submit'));

    expect(component.error()).toBe('Cette adresse email est déjà utilisée.');
  });

  describe('validation', () => {
    beforeEach(() => {
      component.registerModel.set(valid);
    });

    it('should accept valid form', () => {
      expect(component.registerForm().valid()).toBe(true);
    });

    it.each(['email', 'username', 'password'] as const)(
      'has a required error when %s is empty',
      (field) => {
        component.registerModel.update((model) => ({
          ...model,
          [field]: '',
        }));

        expect(component.registerForm[field]().invalid()).toBe(true);
      },
    );

    it.each(['test', '@test.fr', 'test@', 'space t@t.fr'] as const)(
      'has an email error for %s',
      (email) => {
        component.registerModel.update((model) => ({
          ...model,
          email,
        }));

        expect(component.registerForm.email().invalid()).toBe(true);
      },
    );

    it.each([
      { password: 'Azer12!!', valid: true },
      { password: 'Az1!', valid: false },
    ])('accepts password length validity for $password', ({ password, valid }) => {
      component.registerModel.update((model) => ({
        ...model,
        password,
      }));

      expect(component.registerForm.password().valid()).toBe(valid);
    });

    it.each(['password1', 'PASSWORD1', 'Password!', 'Password1'])(
      'rejects password with an invalid format: %s',
      (password) => {
        component.registerModel.update((model) => ({
          ...model,
          password,
        }));

        const errorKinds = component.registerForm
          .password()
          .errors()
          .map((error) => error.kind);

        expect(errorKinds).toContain('pattern');
      },
    );
  });

  describe('submit', () => {
    beforeEach(() => component.registerModel.set(valid));

    it('calls auth.register with form values', () => {
      authMock.register.mockReturnValue(of({ token: 'token' }));

      component.submit(new Event('submit'));

      expect(authMock.register).toHaveBeenCalledWith(valid);
    });

    it('navigates to /posts and stores the token after success', () => {
      authMock.register.mockReturnValue(of({ token: 'token' }));

      component.submit(new Event('submit'));

      expect(sessionMock.login).toHaveBeenCalledWith('token');
      expect(routerMock.navigate).toHaveBeenCalledWith(['/posts']);
      expect(component.error()).toBe('');
    });

    it('stays on the page and displays an error when registration fails', () => {
      authMock.register.mockReturnValue(throwError(() => new Error('Registration failed')));

      component.submit(new Event('submit'));

      expect(component.error()).toBeTruthy();
      expect(routerMock.navigate).not.toHaveBeenCalled();
    });
  });

  describe('template', () => {
    it('disables the submit button when the form is invalid', () => {
      const button = fixture.nativeElement.querySelector(
        'button[type=submit]',
      ) as HTMLButtonElement;

      expect(button.disabled).toBe(true);

      component.registerModel.set(valid);
      fixture.detectChanges();

      expect(button.disabled).toBe(false);
    });

    it('displays the error message when an error exists', () => {
      expect(fixture.nativeElement.querySelector('[data-testid="error-msg"]')).toBeNull();

      component.error.set('Error');
      fixture.detectChanges();

      expect(fixture.nativeElement.querySelector('[data-testid="error-msg"]')).not.toBeNull();
    });
  });
});

describe('Register integration', () => {
  let component: Register;
  let http: HttpTestingController;
  let router: Router;
  let session: Session;
  let harness: RouterTestingHarness;

  const valid: RegisterRequest = {
    email: 'email@test.fr',
    username: 'username',
    password: 'Azer12!!',
  };

  beforeEach(async () => {
    localStorage.removeItem('token');

    await TestBed.configureTestingModule({
      imports: [Register],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([
          { path: 'auth/register', component: Register },
          { path: 'posts', children: [] },
        ]),
      ],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    session = TestBed.inject(Session);
    harness = await RouterTestingHarness.create('/auth/register');
    component = harness.routeDebugElement?.componentInstance as Register;
  });

  afterEach(() => {
    http.verify();
    localStorage.removeItem('token');
  });

  it('sends the form data and navigates to /posts after success', async () => {
    component.registerModel.set(valid);
    component.submit(new Event('submit'));

    const request = http.expectOne({
      method: 'POST',
      url: '/api/auth/register',
    });

    expect(request.request.body).toEqual(valid);

    request.flush({ token: 'token' });
    await harness.fixture.whenStable();

    expect(session.isLogged).toBe(true);
    expect(session.token).toBe('token');
    expect(router.url).toBe('/posts');
  });

  it('stays on the page and displays the translated message when registration fails', () => {
    component.registerModel.set(valid);
    component.submit(new Event('submit'));

    const request = http.expectOne({
      method: 'POST',
      url: '/api/auth/register',
    });

    request.flush(
      {
        code: 'EMAIL_EXISTS',
        message: 'Account already exists',
      },
      { status: 409, statusText: 'Conflict' },
    );

    expect(session.isLogged).toBe(false);
    expect(router.url).toBe('/auth/register');
    expect(component.error()).toBe('Cette adresse email est déjà utilisée.');
  });
});
