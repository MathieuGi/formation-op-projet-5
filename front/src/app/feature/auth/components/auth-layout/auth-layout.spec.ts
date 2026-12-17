import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { AuthLayout } from './auth-layout';

@Component({ template: 'Landing page' })
class LandingPage {}

@Component({ template: 'Authentication form' })
class AuthFormPage {}

describe('AuthLayout', () => {
  let harness: RouterTestingHarness;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: '', component: LandingPage },
          {
            path: 'login',
            component: AuthLayout,
            children: [{ path: '', component: AuthFormPage }],
          },
        ]),
      ],
    }).compileComponents();

    harness = await RouterTestingHarness.create('/login');
    router = TestBed.inject(Router);
  });

  it('should create', () => {
    expect(harness.routeDebugElement?.componentInstance).toBeInstanceOf(AuthLayout);
  });

  it('renders the shared back button', () => {
    expect(harness.routeNativeElement?.querySelector('mdd-back-button')).not.toBeNull();
  });

  it('renders the child route inside the layout', () => {
    expect(harness.routeNativeElement?.textContent).toContain('Authentication form');
  });

  it('navigates to the landing page when the back button is clicked', async () => {
    const backButton = harness.routeNativeElement?.querySelector(
      'mdd-back-button button',
    ) as HTMLButtonElement;

    backButton.click();
    await harness.fixture.whenStable();

    expect(router.url).toBe('/');
    expect(harness.routeDebugElement?.componentInstance).toBeInstanceOf(LandingPage);
  });
});
