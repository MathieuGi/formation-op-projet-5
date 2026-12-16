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
  selector: 'app-register',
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
    required(schemaPath.username, { message: 'Username is required' });

    required(schemaPath.email, { message: 'Email is required' });
    email(schemaPath.email, { message: 'Enter a valid email address' });

    required(schemaPath.password, { message: 'Password is required' });
    minLength(schemaPath.password, 8, { message: 'Password must be at least 8 characters long' });
    pattern(schemaPath.password, /^(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*()_+{}\[\]:;<>,?'"~\\/-]).+$/, {
      message:
        'Password must contain at least one uppercase letter, one number, and one special character',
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
          console.error('Registration failed:', error);

          this.error.set('An error occurred during registration.');

          if (
            error?.error?.code === 'ENTITY_EXISTS' &&
            typeof error.error.message === 'string'
          ) {
            this.error.set(error.error.message);
          }
        },
      });
  }
}
