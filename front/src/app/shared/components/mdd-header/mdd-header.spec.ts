import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router, RouterOutlet } from '@angular/router';
import { Session } from '@core/services/session';
import { MddHeader } from './mdd-header';

@Component({
  standalone: true,
  template: '',
})
class HeaderRouteStub {}

@Component({
  standalone: true,
  imports: [MddHeader, RouterOutlet],
  template: '<mdd-header></mdd-header><router-outlet></router-outlet>',
})
class HeaderTestHost {}

describe('MddHeader', () => {
  const sessionMock = { logout: vi.fn() };
  let fixture: ComponentFixture<HeaderTestHost>;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HeaderTestHost],
      providers: [
        provideRouter([
          { path: '', component: HeaderRouteStub },
          { path: 'posts', component: HeaderRouteStub },
          { path: 'topics', component: HeaderRouteStub },
          { path: 'profile', component: HeaderRouteStub },
        ]),
        { provide: Session, useValue: sessionMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(HeaderTestHost);
    router = TestBed.inject(Router);
    await router.navigateByUrl('/');
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('displays the logo and profile icon', () => {
    const logo = fixture.nativeElement.querySelector(
      '[data-testid="header-logo"]',
    ) as HTMLImageElement;
    const profileIcon = fixture.nativeElement.querySelector(
      '[data-testid="desktop-profile-link"] mat-icon',
    ) as HTMLElement;

    expect(logo.src).toContain('/logo_p6.png');
    expect(logo.alt).toBe('logo');
    expect(profileIcon.textContent).toContain('person');
  });

  it.each([
    { label: 'articles', testId: 'desktop-posts-link', url: '/posts' },
    { label: 'topics', testId: 'desktop-topics-link', url: '/topics' },
    { label: 'profile', testId: 'desktop-profile-link', url: '/profile' },
  ])('navigates to $label', async ({ testId, url }) => {
    const link = fixture.nativeElement.querySelector(
      `[data-testid="${testId}"]`,
    ) as HTMLAnchorElement;

    link.click();
    await fixture.whenStable();

    expect(router.url).toBe(url);
  });

  it('marks only the matching route active in the mobile menu', async () => {
    await router.navigateByUrl('/posts');
    fixture.detectChanges();
    await fixture.whenStable();

    const menuToggle = fixture.nativeElement.querySelector(
      '[data-testid="menu-toggle"]',
    ) as HTMLButtonElement;
    menuToggle.click();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const articlesLink = fixture.nativeElement.querySelector(
      '[data-testid="mobile-posts-link"]',
    ) as HTMLAnchorElement;
    const topicsLink = fixture.nativeElement.querySelector(
      '[data-testid="mobile-topics-link"]',
    ) as HTMLAnchorElement;
    const profileLink = fixture.nativeElement.querySelector(
      '[data-testid="mobile-profile-link"]',
    ) as HTMLAnchorElement;

    expect(articlesLink.classList.contains('route-active')).toBe(true);
    expect(topicsLink.classList.contains('route-active')).toBe(false);
    expect(profileLink.classList.contains('route-active')).toBe(false);
  });
});
