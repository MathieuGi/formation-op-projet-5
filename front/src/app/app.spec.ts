import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { BehaviorSubject } from 'rxjs';
import { Session } from '@core/services/session';
import { App } from './app';

describe('App', () => {
  const isLogged = new BehaviorSubject(false);
  const sessionMock = {
    isLogged$: isLogged.asObservable(),
    logout: vi.fn(),
  };
  let fixture: ComponentFixture<App>;
  let router: Router;

  beforeEach(async () => {
    isLogged.next(false);
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([]), { provide: Session, useValue: sessionMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(App);
    router = TestBed.inject(Router);
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should create the app', () => {
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('displays the header only when logged in', () => {
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('mdd-header')).toBeNull();

    isLogged.next(true);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('mdd-header')).not.toBeNull();
  });
});
