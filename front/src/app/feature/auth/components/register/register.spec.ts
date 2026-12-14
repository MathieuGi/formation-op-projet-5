import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Auth } from '@core/services/auth';
import { of, throwError } from 'rxjs';
import { Register } from './register';

describe('Register', () => {
  let component: Register;
  let fixture: ComponentFixture<Register>;
  const authMock = { register: vi.fn() };

  beforeEach(async () => {
    authMock.register.mockReturnValue(of({ token: 'token' }));

    await TestBed.configureTestingModule({
      imports: [Register],
      providers: [{ provide: Auth, useValue: authMock }],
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
