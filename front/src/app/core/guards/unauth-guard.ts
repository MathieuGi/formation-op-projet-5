import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Session } from '@core/services/session';

export const unauthGuard: CanActivateFn = (route, state) => {
  const sessionService = inject(Session);
  const router = inject(Router);

  if (sessionService.isLogged) {
    router.navigate(['/posts']);
    return false;
  }

  return true;
};
