import { Service } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Service()
export class Session {
  public isLogged: boolean = false;
  public token: string | null;

  private isLoggedSubject = new BehaviorSubject<boolean>(this.isLogged);

  public isLogged$ = this.isLoggedSubject.asObservable();

  constructor() {
    this.token = localStorage.getItem('token');
    this.isLogged = !!this.token;

    this.isLoggedSubject.next(this.isLogged);
  }

  public login(token: string): void {
    this.isLogged = true;
    this.token = token;
    localStorage.setItem('token', token);
    this.isLoggedSubject.next(this.isLogged);
  }

  public logout(): void {
    this.isLogged = false;
    this.token = null;
    localStorage.removeItem('token');
    this.isLoggedSubject.next(this.isLogged);
  }
}
