import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { MddHeader } from '@core/layouts/mdd-header/mdd-header';
import { Session } from '@core/services/session';

@Component({
  imports: [RouterOutlet, MddHeader, CommonModule],
  selector: 'mdd-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  sessionService = inject(Session);
}
