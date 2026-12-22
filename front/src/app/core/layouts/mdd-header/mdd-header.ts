import { NgOptimizedImage } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatToolbarModule } from '@angular/material/toolbar';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { Session } from '@core/services/session';

@Component({
  imports: [
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
    RouterLink,
    RouterLinkActive,
    NgOptimizedImage,
  ],
  selector: 'mdd-header',
  styleUrl: './mdd-header.scss',
  templateUrl: './mdd-header.html',
})
export class MddHeader {
  private sessionService = inject(Session);
  private router = inject(Router);
  readonly menuOpen = signal(false);

  toggleMenu() {
    this.menuOpen.update((isOpen) => !isOpen);
  }

  closeMenu() {
    this.menuOpen.set(false);
  }

  logout() {
    this.closeMenu();
    this.sessionService.logout();
    this.router.navigateByUrl('/', { replaceUrl: true });
  }
}
