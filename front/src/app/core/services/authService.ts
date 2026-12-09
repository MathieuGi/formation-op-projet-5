import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { RegisterRequest } from '@core/models/register-request.interface';
import { Observable, of } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private pathService: string = '/api/auth';
  private http: HttpClient = inject(HttpClient);

  register(request: RegisterRequest): Observable<any> {
    return this.http.post(`${this.pathService}/register`, request);
  }
}
