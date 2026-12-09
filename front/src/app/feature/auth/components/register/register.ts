import { Component, inject, signal } from '@angular/core';
import { form, FormField } from '@angular/forms/signals';
import { AuthService } from '@core/services/authService';
import { RegisterRequest } from '@core/models/register-request.interface';

@Component({
  imports: [FormField],
  selector: 'app-register',
  styleUrl: './register.scss',
  templateUrl: './register.html',
})
export class Register {
  authService: AuthService = inject(AuthService);

  registerModel = signal<RegisterRequest>({
    username: '',
    email: '',
    password: '',
  });

  registerForm = form(this.registerModel);

  submit() {
    const formData: RegisterRequest = this.registerModel();
    console.log(formData);

    this.registerModel.set({
      username: 'test',
      email: 'tests',
      password: 'tests',
    });

    this.authService.register(this.registerModel());
  }
}
