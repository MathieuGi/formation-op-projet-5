import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { Landing } from './landing';

describe('Landing', () => {
  let harness: RouterTestingHarness;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: '', component: Landing },
          { path: 'auth/login', children: [] },
          { path: 'auth/register', children: [] },
        ]),
      ],
    }).compileComponents();

    harness = await RouterTestingHarness.create('/');
    router = TestBed.inject(Router);
  });

  it('should create', () => {
    expect(harness.routeDebugElement?.componentInstance).toBeInstanceOf(Landing);
  });

  it('displays the application logo', () => {
    const logo = harness.routeNativeElement?.querySelector('img') as HTMLImageElement;

    expect(logo.src).toContain('/logo_p6.png');
    expect(logo.alt).toBe('Logo MDD');
  });

  it('displays the login and registration buttons', () => {
    const buttons = Array.from(
      harness.routeNativeElement?.querySelectorAll('button') as NodeListOf<HTMLButtonElement>,
    );

    expect(buttons.map((button) => button.textContent?.trim())).toEqual([
      'Se connecter',
      "S'inscrire",
    ]);
  });

  it('navigates to the login page when the login button is clicked', async () => {
    const loginButton = harness.routeNativeElement?.querySelector(
      'button:first-of-type',
    ) as HTMLButtonElement;

    loginButton.click();
    await harness.fixture.whenStable();

    expect(router.url).toBe('/auth/login');
  });

  it('navigates to the registration page when the registration button is clicked', async () => {
    const registrationButton = harness.routeNativeElement?.querySelector(
      'button:last-of-type',
    ) as HTMLButtonElement;

    registrationButton.click();
    await harness.fixture.whenStable();

    expect(router.url).toBe('/auth/register');
  });
});
