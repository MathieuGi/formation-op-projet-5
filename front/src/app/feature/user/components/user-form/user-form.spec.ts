import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Session } from '@core/services/session';
import { IUser } from '@core/models/user.interface';
import { User } from '@feature/user/services/user';
import { of, throwError } from 'rxjs';
import { UserForm } from './user-form';

describe('UserForm', () => {
  let component: UserForm;
  let fixture: ComponentFixture<UserForm>;
  const currentUser: IUser = {
    username: 'test-user',
    email: 'test@example.com',
  };
  const userServiceMock = {
    me: vi.fn(() => of(currentUser)),
    update: vi.fn(() => of({ token: 'test-token' })),
  };
  const sessionServiceMock = { login: vi.fn() };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UserForm],
      providers: [
        { provide: User, useValue: userServiceMock },
        { provide: Session, useValue: sessionServiceMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(UserForm);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('prefills username and email from the user service', () => {
    const inputs = fixture.nativeElement.querySelectorAll('input') as NodeListOf<HTMLInputElement>;
    const submitButton = fixture.nativeElement.querySelector('button') as HTMLButtonElement;

    expect(userServiceMock.me).toHaveBeenCalledOnce();
    expect(inputs).toHaveLength(3);
    expect(inputs[0].value).toBe(currentUser.username);
    expect(inputs[1].value).toBe(currentUser.email);
    expect(inputs[2].value).toBe('');
    expect(inputs[2].type).toBe('password');
    expect(submitButton.disabled).toBe(true);
  });

  it('enables the submit button after a field changes', async () => {
    const usernameInput = fixture.nativeElement.querySelector('input#username') as HTMLInputElement;
    const submitButton = fixture.nativeElement.querySelector('button') as HTMLButtonElement;

    usernameInput.value = 'updated-user';
    usernameInput.dispatchEvent(new Event('input', { bubbles: true }));
    await fixture.whenStable();
    fixture.detectChanges();

    expect(component.profileModel().username).toBe('updated-user');
    expect(submitButton.disabled).toBe(false);
  });

  it('shows a success message when the profile update succeeds', () => {
    component.submit(new Event('submit'));
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.success-message').textContent).toContain(
      'Profil mis à jour avec succès.',
    );
    expect(sessionServiceMock.login).toHaveBeenCalledWith('test-token');
  });

  it('shows an error message when the profile update fails', () => {
    userServiceMock.update.mockReturnValueOnce(throwError(() => new Error('Request failed')));

    component.submit(new Event('submit'));
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.error-message').textContent).toContain(
      'Une erreur est survenue lors de la mise à jour du profil.',
    );
    expect(fixture.nativeElement.querySelector('.success-message')).toBeNull();
  });
});
