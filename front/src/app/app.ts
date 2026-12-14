import { Component, inject, signal } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { Session } from '@core/services/session';

@Component({
  imports: [RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('mdd');
  private sessionService = inject(Session);
  private router = inject(Router);

  logout = () => {
    this.sessionService.logout();
    this.router.navigate(['']);
  };
}
