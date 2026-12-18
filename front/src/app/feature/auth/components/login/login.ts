import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { form, required } from '@angular/forms/signals';
import { Router } from '@angular/router';
import { LoginRequest } from '@core/models/requests/login-request.interface';
import { AuthResponse } from '@core/models/responses/auth-response.interface';
import { Auth } from '@feature/auth/services/auth';
import { Session } from '@core/services/session';
import { MddInput } from '@shared/components/mdd-input/mdd-input';
import { take } from 'rxjs';

@Component({
  imports: [MddInput],
  selector: 'mdd-login',
  styleUrl: './login.scss',
  templateUrl: './login.html',
})
export class Login {
  private authService = inject(Auth);
  private sessionService = inject(Session);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);
  error = signal<string>('');

  LoginModel = signal<LoginRequest>({ identifier: '', password: '' });

  loginForm = form(this.LoginModel, (schemaPath) => {
    required(schemaPath.identifier, { message: "l'identifiant est obligatoire" });
    required(schemaPath.password, { message: 'Le mot de passe est obligatoire' });
  });

  submit(event: Event) {
    event.preventDefault();

    this.authService
      .login(this.LoginModel())
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: (response: AuthResponse) => {
          this.error.set('');
          this.sessionService.login(response?.token);
          this.router.navigate(['/posts']);
        },
        error: (error) => {
          this.error.set('Une erreur est survenue lors de la connexion');

          if (error.error?.code === 'AUTHENTICATION_ERROR') {
            this.error.set('Identifiant ou mot de passe incorrecte');
          }
        },
      });
  }
}
