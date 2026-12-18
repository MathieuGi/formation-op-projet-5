import { Component } from '@angular/core';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterOutlet } from '@angular/router';
import { MddBackButton } from '@shared/components/mdd-back-button/mdd-back-button';

@Component({
  imports: [MddBackButton, RouterOutlet, MatToolbarModule],
  selector: 'mdd-auth-layout',
  styleUrl: './auth-layout.scss',
  templateUrl: './auth-layout.html',
})
export class AuthLayout {}
