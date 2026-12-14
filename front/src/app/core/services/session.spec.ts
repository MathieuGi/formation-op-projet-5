import { TestBed } from '@angular/core/testing';
import { Session } from './session';

describe('Session', () => {
  beforeEach(() => {
    localStorage.removeItem('token');
    TestBed.configureTestingModule({});
  });

  afterEach(() => {
    localStorage.removeItem('token');
  });

  it('should be created', () => {
    const service = TestBed.inject(Session);

    expect(service).toBeTruthy();
  });

  it('restores the session from a token in localStorage', () => {
    localStorage.setItem('token', 'stored-token');

    const service = TestBed.inject(Session);

    expect(service.token).toBe('stored-token');
    expect(service.isLogged).toBe(true);
  });

  it('stores the token and emits the logged-in state on login', () => {
    const service = TestBed.inject(Session);
    const states: boolean[] = [];
    service.isLogged$.subscribe((isLogged) => states.push(isLogged));

    service.login('new-token');

    expect(localStorage.getItem('token')).toBe('new-token');
    expect(service.token).toBe('new-token');
    expect(service.isLogged).toBe(true);
    expect(states).toEqual([false, true]);
  });

  it('removes the token and emits the logged-out state on logout', () => {
    localStorage.setItem('token', 'stored-token');
    const service = TestBed.inject(Session);
    const states: boolean[] = [];
    service.isLogged$.subscribe((isLogged) => states.push(isLogged));

    service.logout();

    expect(localStorage.getItem('token')).toBeNull();
    expect(service.token).toBeNull();
    expect(service.isLogged).toBe(false);
    expect(states).toEqual([true, false]);
  });
});
