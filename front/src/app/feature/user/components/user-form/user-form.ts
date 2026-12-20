import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { form } from '@angular/forms/signals';
import { IUser } from '@core/models/user.interface';
import { Session } from '@core/services/session';
import { User } from '@feature/user/services/user';
import { MddInput } from '@shared/components/mdd-input/mdd-input';
import { take } from 'rxjs';

type ProfileModel = Omit<IUser, 'password'> & { password: string };

@Component({
  imports: [MddInput],
  selector: 'mdd-user-form',
  styleUrl: './user-form.scss',
  templateUrl: './user-form.html',
})
export class UserForm implements OnInit {
  private userService = inject(User);
  private sessionService = inject(Session);
  private destroyRef = inject(DestroyRef);

  public error = signal<string>('');
  public success = signal<string>('');

  readonly profileModel = signal<ProfileModel>({
    username: '',
    email: '',
    password: '',
  });
  readonly profileForm = form(this.profileModel);

  ngOnInit(): void {
    this.userService
      .me()
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: (user) =>
          this.profileModel.update((model) => ({
            ...model,
            username: user.username,
            email: user.email,
          })),
      });
  }

  submit(event: Event) {
    event.preventDefault();
    this.error.set('');
    this.success.set('');

    this.userService
      .update(this.profileModel())
      .pipe(takeUntilDestroyed(this.destroyRef), take(1))
      .subscribe({
        next: (res) => {
          this.success.set('Profil mis à jour avec succès.');
          this.sessionService.login(res?.token);
        },
        error: () => this.error.set('Une erreur est survenue lors de la mise à jour du profil.'),
      });
  }
}
