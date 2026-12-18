import { Component, DestroyRef, inject, signal } from '@angular/core';
import { email, form, minLength, pattern, required } from '@angular/forms/signals';
import { Auth } from '@feature/auth/services/auth';
import { RegisterRequest } from '@core/models/requests/register-request.interface';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { take } from 'rxjs';
import { MddInput } from '@shared/components/mdd-input/mdd-input';
import { Session } from '@core/services/session';
import { Router } from '@angular/router';

@Component({
  imports: [MddInput],
  selector: 'mdd-register',
  styleUrl: './register.scss',
  templateUrl: './register.html',
})
export class Register {
  private authService: Auth = inject(Auth);
  private sessionService = inject(Session);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);

  error = signal<string>('');

  registerModel = signal<RegisterRequest>({
    username: '',
    email: '',
    password: '',
  });

  registerForm = form(this.registerModel, (schemaPath) => {
    required(schemaPath.username, { message: "Le nom d'utilisateur est obligatoire." });

    required(schemaPath.email, { message: "l'Email est obligatoire." });
    email(schemaPath.email, { message: "Le format d'email est invalide." });

    required(schemaPath.password, { message: 'Le Mot de passe est obligatoire.' });
    minLength(schemaPath.password, 8, {
      message: "Le mot de passe doit être d'au moins 8 caractères.",
    });
    pattern(schemaPath.password, /^(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()_+{}\[\]:;<>,?'"~\\/-]).+$/, {
      message:
        'Le mot de passe doit contenir au moins une lettre majuscule, un chiffre et un caractère spécial.',
    });
  });

  submit(event: Event) {
    event.preventDefault();

    this.authService
      .register(this.registerModel())
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: (response) => {
          this.error.set('');
          this.sessionService.login(response.token);
          this.router.navigate(['/posts']);
        },
        error: (error) => {
          this.error.set('An error occurred during registration.');

          if (error?.error?.code === 'EMAIL_EXISTS') {
            this.error.set('Cette adresse email est déjà utilisée.');
          } else if (error?.error?.code === 'USERNAME_EXISTS') {
            this.error.set("Ce nom d'utilisateur est déjà utilisé.");
          }
        },
      });
  }
}
