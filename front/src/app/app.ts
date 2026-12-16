import { Component, inject, signal } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { Session } from '@core/services/session';
import { MddHeader } from '@shared/components/mdd-header/mdd-header';

@Component({
  imports: [RouterOutlet, MddHeader],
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
