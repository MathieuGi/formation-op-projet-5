import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { MddBackButton } from './mdd-back-button';

describe('MddBackButton', () => {
  let harness: RouterTestingHarness;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: '', component: MddBackButton },
          { path: 'target', component: MddBackButton },
        ]),
      ],
    }).compileComponents();

    harness = await RouterTestingHarness.create('/target');
    router = TestBed.inject(Router);
  });

  it('renders an accessible back button with its icon', () => {
    const button = harness.routeNativeElement?.querySelector(
      'button',
    ) as HTMLButtonElement;
    const icon = button.querySelector('img') as HTMLImageElement;

    expect(button.type).toBe('button');
    expect(button.getAttribute('aria-label')).toBe('Retour à la page précédente');
    expect(icon.src).toContain('/arrow_back.png');
  });

  it('navigates to the landing page when clicked', async () => {
    const button = harness.routeNativeElement?.querySelector(
      'button',
    ) as HTMLButtonElement;

    button.click();
    await harness.fixture.whenStable();

    expect(router.url).toBe('/');
  });
});
