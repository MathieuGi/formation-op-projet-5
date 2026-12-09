import { Injectable } from '@angular/core';
import { RegisterRequest } from '@core/models/register-request.interface';
import { Observable, of } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private pathService: string = '/api/auth';

  register(request: RegisterRequest): Observable<any> {
    return of();
  }
}
