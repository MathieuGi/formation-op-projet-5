import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Auth } from '@feature/auth/services/auth';
import { Session } from '@core/services/session';
import { of, throwError } from 'rxjs';
import { Register } from './register';
import { Router } from '@angular/router';

describe('Register', () => {
  let component: Register;
  let fixture: ComponentFixture<Register>;
  const authMock = { register: vi.fn() };
  const sessionMock = { login: vi.fn() };
  const routerMock = { navigate: vi.fn() };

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
    await fixture.whenStable();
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

  it('shows the server message when the account already exists', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    authMock.register.mockReturnValue(
      throwError(() => ({
        error: { code: 'ENTITY_EXISTS', message: 'Account already exists' },
      })),
    );

    component.submit(new Event('submit'));

    expect(component.error()).toBe('Account already exists');
  });
});
