import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { Auth } from '@feature/auth/services/auth';
import { Session } from '@core/services/session';
import { of, throwError } from 'rxjs';
import { Login } from './login';

describe('Login', () => {
  let component: Login;
  let fixture: ComponentFixture<Login>;
  const authMock = { login: vi.fn() };
  const sessionMock = { login: vi.fn() };
  const routerMock = { navigate: vi.fn() };

  beforeEach(async () => {
    authMock.login.mockReturnValue(of({ token: 'token' }));

    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        { provide: Auth, useValue: authMock },
        { provide: Session, useValue: sessionMock },
        { provide: Router, useValue: routerMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Login);
    component = fixture.componentInstance;
    await fixture.whenStable();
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
    expect(authMock.login).toHaveBeenCalledWith(request);
    expect(sessionMock.login).toHaveBeenCalledWith('token');
    expect(routerMock.navigate).toHaveBeenCalledWith(['/posts']);
  });

  it('shows the server message for invalid credentials', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    authMock.login.mockReturnValue(
      throwError(() => ({
        error: { code: 'INVALID_CREDENTIALS', message: 'Invalid credentials' },
      })),
    );

    component.submit(new Event('submit'));

    expect(component.error()).toBe('Invalid credentials');
  });
});
