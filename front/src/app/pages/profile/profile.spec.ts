import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Session } from '@core/services/session';
import { User } from '@feature/user/services/user';
import { of } from 'rxjs';
import { Profile } from './profile';

describe('Profile', () => {
  let component: Profile;
  let fixture: ComponentFixture<Profile>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Profile],
      providers: [
        {
          provide: User,
          useValue: { me: vi.fn(() => of({ username: 'test-user', email: 'test@example.com' })) },
        },
        { provide: Session, useValue: { login: vi.fn() } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Profile);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the divider after the user form', () => {
    expect(fixture.nativeElement.querySelector('mdd-form + mat-divider')).not.toBeNull();
  });
});
